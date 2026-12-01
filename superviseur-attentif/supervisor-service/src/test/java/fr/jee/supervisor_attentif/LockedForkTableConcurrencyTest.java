package fr.jee.supervisor_attentif;

import fr.jee.supervisor_attentif.service.LockedForkTable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LockedForkTableConcurrencyTest {
    @Test
    void competingPairRequestsCannotDeadlockOrPartiallyAcquireForks() throws Exception {
        LockedForkTable table = new LockedForkTable(2);
        CountDownLatch start = new CountDownLatch(1);

        try (var executor = Executors.newFixedThreadPool(2)) {
            var first = executor.submit(() -> {
                start.await();
                return table.takeBoth(10, 0, 1);
            });
            var second = executor.submit(() -> {
                start.await();
                return table.takeBoth(11, 1, 0);
            });

            start.countDown();

            boolean firstAcquired = first.get(5, TimeUnit.SECONDS);
            boolean secondAcquired = second.get(5, TimeUnit.SECONDS);
            assertTrue(firstAcquired ^ secondAcquired);

            int winner = firstAcquired ? 10 : 11;
            table.release(0, winner);
            table.release(1, winner);
            assertTrue(table.isAvailable(0));
            assertTrue(table.isAvailable(1));
        }
    }

    @Test
    void failedPairRequestDoesNotReserveAnAvailableFork() {
        LockedForkTable table = new LockedForkTable(3);
        assertTrue(table.take(1, 11));

        assertFalse(table.takeBoth(10, 0, 1));

        assertTrue(table.isAvailable(0));
        assertFalse(table.isAvailable(1));
    }
}
