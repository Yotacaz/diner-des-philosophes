package fr.jee.philosopher_service;

import fr.jee.philosopher_service.Philosophe.PhilosopherLoopService;
import fr.jee.philosopher_service.client.SupervisorClient;
import fr.jee.philosopher_service.Philosophe.PhilosopherStateEvent;
import fr.jee.philosopher_service.Philosophe.PhilosopherStateProducer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;

class PhilosopherDeadlockIntegrationTest {

    private InMemorySupervisorClient supervisorClient;
    private PhilosopherStateProducer stateProducer;

    @BeforeEach
    void setUp() {
        supervisorClient = new InMemorySupervisorClient(5);
        stateProducer = mock(PhilosopherStateProducer.class);
        lenient().when(stateProducer.publish(any(PhilosopherStateEvent.class)))
                .thenReturn(CompletableFuture.completedFuture(null));
    }

    @Test
    void twoPhilosophersHoldingOppositeForksBecomeDeadlocked() throws Exception {
        CyclicBarrier bothFirstForksAcquired = new CyclicBarrier(2);
        AtomicInteger firstPhilosopherSecondForkChecks = new AtomicInteger();
        AtomicInteger secondPhilosopherSecondForkChecks = new AtomicInteger();

        PhilosopherLoopService first = new PhilosopherLoopService(
                synchronizeAfterFirstFork(
                        supervisorClient, 10, 0, bothFirstForksAcquired, firstPhilosopherSecondForkChecks),
                stateProducer,
                10, 0, 1);

        PhilosopherLoopService second = new PhilosopherLoopService(
                synchronizeAfterFirstFork(
                        supervisorClient, 11, 1, bothFirstForksAcquired, secondPhilosopherSecondForkChecks),
                stateProducer,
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
        new PhilosopherLoopService(supervisorClient, stateProducer, 12, 2, 3).runCycle();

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

    private static final class InMemorySupervisorClient implements SupervisorClient {
        private final Map<Integer, Integer> forkOwners = new ConcurrentHashMap<>();
        private final int forkCount;

        private InMemorySupervisorClient(int forkCount) {
            this.forkCount = forkCount;
        }

        @Override
        public ForkAvailabilityResponse getAvailability(int forkId) {
            boolean free = forkId >= 0 && forkId < forkCount && !forkOwners.containsKey(forkId);
            return new ForkAvailabilityResponse(forkId, free);
        }

        @Override
        public ResponseEntity<Void> take(int forkId, TakeForkRequest request) {
            Integer currentOwner = forkOwners.putIfAbsent(forkId, request.philosopherId());
            if (currentOwner == null || currentOwner == request.philosopherId()) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }

        @Override
        public ResponseEntity<Void> release(int forkId, int requestingPhilosopherId) {
            Integer owner = forkOwners.get(forkId);
            if (owner != null && owner == requestingPhilosopherId) {
                forkOwners.remove(forkId);
            }
            return ResponseEntity.noContent().build();
        }
    }
}