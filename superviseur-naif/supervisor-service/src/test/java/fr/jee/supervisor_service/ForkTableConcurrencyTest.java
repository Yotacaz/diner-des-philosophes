package fr.jee.supervisor_service;

import fr.jee.supervisor_service.service.InMemoryForkTable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotEquals;

class ForkTableConcurrencyTest {
    @Test
    void concurrentClaimsForOneForkHaveOnlyOneWinner() throws Exception {
        InMemoryForkTable table = new InMemoryForkTable(1);
        CyclicBarrier start = new CyclicBarrier(3);

        try (var executor = Executors.newFixedThreadPool(2)) {
            var firstClaim = executor.submit(() -> {
                start.await();
                return table.take(0, 10);
            });
            var secondClaim = executor.submit(() -> {
                start.await();
                return table.take(0, 11);
            });

            start.await();

            assertNotEquals(
                    firstClaim.get(5, TimeUnit.SECONDS),
                    secondClaim.get(5, TimeUnit.SECONDS));
        }
    }
}
