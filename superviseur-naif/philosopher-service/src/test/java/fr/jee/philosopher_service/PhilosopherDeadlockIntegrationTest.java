package fr.jee.philosopher_service;

import fr.jee.philosopher_service.Philosophe.PhilosopherLoopService;
import fr.jee.philosopher_service.client.SupervisorClient;
import fr.jee.philosopher_service.client.SupervisorClientConfig;
import fr.jee.supervisor_service.SupervisorServiceApplication;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PhilosopherDeadlockIntegrationTest {
    private static ConfigurableApplicationContext supervisorContext;
    private static SupervisorClient supervisorClient;

    @BeforeAll
    static void startSupervisor() {
        supervisorContext = new SpringApplicationBuilder(SupervisorServiceApplication.class)
                .properties("server.port=0", "supervisor.fork-count=5", "spring.main.banner-mode=off")
                .run();

        Integer port = supervisorContext.getEnvironment().getProperty("local.server.port", Integer.class);
        if (port == null) {
            throw new IllegalStateException("The supervisor did not publish its HTTP port");
        }
        supervisorClient = new SupervisorClientConfig().supervisorClient("http://localhost:" + port);
    }

    @AfterAll
    static void stopSupervisor() {
        if (supervisorContext != null) {
            supervisorContext.close();
        }
    }

    @Test
    void twoPhilosophersHoldingOppositeForksBecomeDeadlockedOverHttp() throws Exception {
        CyclicBarrier bothFirstForksAcquired = new CyclicBarrier(2);
        AtomicInteger firstPhilosopherSecondForkChecks = new AtomicInteger();
        AtomicInteger secondPhilosopherSecondForkChecks = new AtomicInteger();
        PhilosopherLoopService first = new PhilosopherLoopService(
                synchronizeAfterFirstFork(
                        supervisorClient, 10, 0, bothFirstForksAcquired, firstPhilosopherSecondForkChecks),
                10, 0, 1);
        PhilosopherLoopService second = new PhilosopherLoopService(
                synchronizeAfterFirstFork(
                        supervisorClient, 11, 1, bothFirstForksAcquired, secondPhilosopherSecondForkChecks),
                11, 1, 0);

        try (var executor = Executors.newFixedThreadPool(2)) {
            var firstCycle = executor.submit(first::runCycle);
            var secondCycle = executor.submit(second::runCycle);
            firstCycle.get(10, TimeUnit.SECONDS);
            secondCycle.get(10, TimeUnit.SECONDS);
        }

        assertFalse(bothFirstForksAcquired.isBroken(), "Both philosophers should acquire their first fork");
        assertEquals(1, firstPhilosopherSecondForkChecks.get());
        assertEquals(1, secondPhilosopherSecondForkChecks.get());
        assertFalse(supervisorClient.getAvailability(0).available(), "Philosopher 10 should keep fork 0");
        assertFalse(supervisorClient.getAvailability(1).available(), "Philosopher 11 should keep fork 1");
    }

    @Test
    void philosopherReleasesBothForksAfterEating() {
        new PhilosopherLoopService(supervisorClient, 12, 2, 3).runCycle();

        assertTrue(supervisorClient.getAvailability(2).available());
        assertTrue(supervisorClient.getAvailability(3).available());
    }

    private static SupervisorClient synchronizeAfterFirstFork(
            SupervisorClient delegate,
            int philosopherId,
            int firstForkId,
            CyclicBarrier barrier,
            AtomicInteger secondForkChecks) {
        return new SupervisorClient() {
            @Override
            public ForkAvailabilityResponse getAvailability(int forkId) {
                if (forkId != firstForkId) {
                    secondForkChecks.incrementAndGet();
                }
                return delegate.getAvailability(forkId);
            }

            @Override
            public ResponseEntity<Void> take(int forkId, TakeForkRequest request) {
                ResponseEntity<Void> response = delegate.take(forkId, request);
                if (request.philosopherId() == philosopherId && forkId == firstForkId) {
                    if (!response.getStatusCode().is2xxSuccessful()) {
                        throw new AssertionError("Expected the first fork reservation to succeed");
                    }
                    try {
                        barrier.await(5, TimeUnit.SECONDS);
                    } catch (Exception exception) {
                        throw new IllegalStateException("Philosophers did not reach the barrier", exception);
                    }
                }
                return response;
            }

            @Override
            public ResponseEntity<Void> release(int forkId, int requestingPhilosopherId) {
                return delegate.release(forkId, requestingPhilosopherId);
            }
        };
    }
}
