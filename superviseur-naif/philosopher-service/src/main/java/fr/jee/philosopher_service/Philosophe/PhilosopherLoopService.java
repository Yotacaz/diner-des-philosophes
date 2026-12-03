package fr.jee.philosopher_service.Philosophe;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;

import fr.jee.philosopher_service.client.SupervisorClient;
import fr.jee.philosopher_service.client.SupervisorClient.ForkAvailabilityResponse;
import fr.jee.philosopher_service.client.SupervisorClient.TakeForkRequest;
import fr.jee.philosopher_service.config.PhilosopherProperties;

import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class PhilosopherLoopService {

    private static final Logger log = LoggerFactory.getLogger(PhilosopherLoopService.class);

    private final SupervisorClient supervisorClient;
    private final PhilosopherStateProducer stateProducer;
    private final String philosopherName;
    private final int philosopherId;
    private final int leftFork;
    private final int rightFork;

    @Autowired
    public PhilosopherLoopService(
            SupervisorClient supervisorClient,
            PhilosopherStateProducer stateProducer,
            PhilosopherProperties properties,
            @Value("${philosopher.id:0}") int philosopherId,
            @Value("${philosopher.left-fork:0}") int leftFork,
            @Value("${philosopher.right-fork:1}") int rightFork) {
        this.supervisorClient = Objects.requireNonNull(supervisorClient, "supervisorClient ne peut pas être null");
        this.stateProducer = Objects.requireNonNull(stateProducer, "stateProducer ne peut pas être null");
        this.philosopherId = philosopherId;
        this.philosopherName = resolvePhilosopherName(properties, philosopherId);
        this.leftFork = leftFork;
        this.rightFork = rightFork;
    }

    public PhilosopherLoopService(
            SupervisorClient supervisorClient,
            PhilosopherStateProducer stateProducer,
            int philosopherId,
            int leftFork,
            int rightFork) {
        this(supervisorClient, stateProducer, null, philosopherId, leftFork, rightFork);
    }

    private static String resolvePhilosopherName(PhilosopherProperties properties, int philosopherId) {
    if (properties != null && properties.getNames() != null && !properties.getNames().isEmpty()) {
        int idx = properties.getIndex();
        if (idx >= 0 && idx < properties.getNames().size()) {
            return properties.getThisPhilosopherName().trim();
        }
        if (philosopherId >= 0 && philosopherId < properties.getNames().size()) {
            return properties.getNames().get(philosopherId).trim();
        }
    }
    return "philosopher-" + philosopherId;
}

    @Scheduled(fixedDelayString = "${philosopher.cycle-delay-ms:1000}")
    public void runCycle() {
        try {
            publishState(State.THINKING);
            think();

            log.info("[P{}] HUNGRY", philosopherId);
            publishState(State.HUNGRY);

            if (!acquireStepByStep(leftFork)) {
                return;
            }

            if (!acquireStepByStep(rightFork)) {
                return;
            }

            publishState(State.EATING);
            eat();

            releaseFork(leftFork);
            releaseFork(rightFork);
            publishState(State.THINKING);

            log.info("[P{}] DONE", philosopherId);
        } catch (Exception e) {
            log.warn("[P{}] Supervisor or Kafka error: {}", philosopherId, e.getMessage(), e);
        }
    }

    private void publishState(State state) {
        PhilosopherStateEvent event = new PhilosopherStateEvent(philosopherName, state, Instant.now());
        if (log.isInfoEnabled()) {
            log.info(event.toString());
        }
        stateProducer.publish(event).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Erreur d'envoi Kafka pour {}", philosopherName, ex);
            }
        });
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