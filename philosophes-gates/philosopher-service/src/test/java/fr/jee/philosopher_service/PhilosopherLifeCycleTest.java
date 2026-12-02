package fr.jee.philosopher_service;

import fr.jee.philosopher_service.Philosophe.Philosopher;
import fr.jee.philosopher_service.Philosophe.State;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class PhilosopherLifeCycleTest {

    @Mock
    private PhilosopherStateProducer producer;

    @Test
    void vivre_doitSArreterProprementLorsDUNEInterruptionPendantLeSommeil() throws InterruptedException {
        Philosopher philosopher = new Philosopher("Socrate", State.THINKING, producer);

        Thread worker = new Thread(philosopher::vivre, "philosopher-socrate");
        worker.start();

        // Laisse le temps au thread d'entrer dans Thread.sleep(...)
        Thread.sleep(100);
        worker.interrupt();

        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> {
            worker.join();
        });

        assertFalse(worker.isAlive());
        verifyNoInteractions(producer);
    }
}
