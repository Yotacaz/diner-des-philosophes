package fr.jee.philosopher_service.service;

import fr.jee.philosopher_service.client.SupervisorClient;
import fr.jee.philosopher_service.client.SupervisorClient.TakeBothForksRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;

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

            if (!acquireBothForks()) {
                return;
            }

            try {
                eat();
            } finally {
                releaseBothForks();
            }

            log.info("[P{}] DONE", philosopherId);
        } catch (Exception e) {
            log.warn("[P{}] Supervisor HTTP error: {}", philosopherId, e.getMessage());
        }
    }

    private boolean acquireBothForks() {
        try {
            supervisorClient.takeBoth(new TakeBothForksRequest(philosopherId, leftFork, rightFork));
            log.info("[P{}] Acquired forks {} and {}", philosopherId, leftFork, rightFork);
            return true;
        } catch (HttpClientErrorException.Conflict ex) {
            log.debug("[P{}] Forks {} or {} unavailable (409 Conflict)", philosopherId, leftFork, rightFork);
            return false;
        }
    }

    private void releaseBothForks() {
        supervisorClient.release(leftFork, philosopherId);
        supervisorClient.release(rightFork, philosopherId);
        log.info("[P{}] Released forks {} and {}", philosopherId, leftFork, rightFork);
    }

    private void think() throws InterruptedException {
        Thread.sleep(ThreadLocalRandom.current().nextInt(200, 800));
    }

    private void eat() throws InterruptedException {
        log.info("[P{}] EATING with forks {} and {}", philosopherId, leftFork, rightFork);
        Thread.sleep(ThreadLocalRandom.current().nextInt(300, 900));
    }
}