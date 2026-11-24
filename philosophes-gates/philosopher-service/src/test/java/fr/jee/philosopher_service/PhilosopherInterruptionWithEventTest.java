package fr.jee.philosopher_service;

import fr.jee.philosopher_service.Philosophe.Philosopher;
import fr.jee.philosopher_service.Philosophe.PhilosopherStateEvent;
import fr.jee.philosopher_service.Philosophe.State;
import fr.jee.philosopher_service.PhilosopherStateProducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PhilosopherInterruptionWithEventTest {

    @Mock
    private PhilosopherStateProducer producer;

    @Test
    void vivre_doitPublierPuisSArreterProprementSurInterruption() throws Exception {
        CountDownLatch eventPublished = new CountDownLatch(1);
        Philosopher philosopher = new Philosopher("Platon", State.THINKING, producer);

        when(producer.publish(any(PhilosopherStateEvent.class))).thenAnswer(invocation -> {
            eventPublished.countDown();
            return CompletableFuture.completedFuture(null);
        });

        Thread worker = new Thread(philosopher::vivre, "philosopher-platon");
        worker.start();

        // Attend qu'un cycle complet (3 à 10 s dans vivre()) produise un événement
        boolean published = eventPublished.await(12, TimeUnit.SECONDS);
        assertTrue(published, "Un événement aurait dû être publié avant l'interruption");

        worker.interrupt();

        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> {
            worker.join();
        });
        assertFalse(worker.isAlive());
        verify(producer, atLeastOnce()).publish(any(PhilosopherStateEvent.class));
    }
}