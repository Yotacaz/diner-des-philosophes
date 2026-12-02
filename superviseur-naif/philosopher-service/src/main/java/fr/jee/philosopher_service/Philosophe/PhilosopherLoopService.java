package fr.jee.philosopher_service.Philosophe;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;

import fr.jee.philosopher_service.client.SupervisorClient;
import fr.jee.philosopher_service.client.SupervisorClient.ForkAvailabilityResponse;
import fr.jee.philosopher_service.client.SupervisorClient.TakeForkRequest;

import java.util.concurrent.ThreadLocalRandom;

@Service
public class PhilosopherLoopService {

    private static final Logger log = LoggerFactory.getLogger(PhilosopherLoopService.class);

    private final SupervisorClient supervisorClient;
    private final int philosopherId;
    private final int leftFork;
    private final int rightFork;

    public PhilosopherLoopService(
            SupervisorClient supervisorClient,
            @Value("${philosopher.id:0}") int philosopherId,
            @Value("${philosopher.left-fork:0}") int leftFork,
            @Value("${philosopher.right-fork:1}") int rightFork) {
        this.supervisorClient = supervisorClient;
        this.philosopherId = philosopherId;
        this.leftFork = leftFork;
        this.rightFork = rightFork;
    }

    @Scheduled(fixedDelayString = "${philosopher.cycle-delay-ms:1000}")
    public void runCycle() {
        try {
            think();
            log.info("[P{}] HUNGRY", philosopherId);

            if (!acquireStepByStep(leftFork)) {
                return;
            }

            if (!acquireStepByStep(rightFork)) {
                releaseFork(leftFork);
                return;
            }

            eat();
            releaseFork(leftFork);
            releaseFork(rightFork);
            log.info("[P{}] DONE", philosopherId);
        } catch (Exception e) {
            log.warn("[P{}] Supervisor HTTP error: {}", philosopherId, e.getMessage());
        }
    }

    private boolean acquireStepByStep(int forkId) {
        ForkAvailabilityResponse availability = supervisorClient.getAvailability(forkId);
        if (availability == null || !availability.available()) {
            return false;
        }

        try {
            supervisorClient.take(forkId, new TakeForkRequest(philosopherId));
            log.info("[P{}] Acquired fork {}", philosopherId, forkId);
            return true;
        } catch (RestClientResponseException ex) {
            log.debug("[P{}] Failed to acquire fork {} ({})", philosopherId, forkId, ex.getStatusCode());
            return false;
        }
    }

    private void releaseFork(int forkId) {
        supervisorClient.release(forkId, philosopherId);
        log.info("[P{}] Released fork {}", philosopherId, forkId);
    }

    private void think() throws InterruptedException {
        Thread.sleep(ThreadLocalRandom.current().nextInt(200, 800));
    }

    private void eat() throws InterruptedException {
        log.info("[P{}] EATING with forks {} and {}", philosopherId, leftFork, rightFork);
        Thread.sleep(ThreadLocalRandom.current().nextInt(300, 900));
    }
}