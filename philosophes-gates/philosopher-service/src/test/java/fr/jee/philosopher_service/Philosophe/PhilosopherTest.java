package fr.jee.philosopher_service.Philosophe;

import fr.jee.philosopher_service.PhilosopherStateProducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.support.SendResult;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PhilosopherTest {

    @Mock
    private PhilosopherStateProducer producer;

    @Test
    void doitFaireAvancerLEtatEtAppelerPublish() {
        Philosopher philosopher = new Philosopher("Socrate", State.THINKING, producer);

        // 1. Définir ce que le mock doit retourner (évite NullPointerException sur whenComplete)
        when(producer.publish(any(PhilosopherStateEvent.class)))
                .thenReturn(CompletableFuture.completedFuture(null));

        // 2. Appeler la méthode à tester
        PhilosopherStateEvent event = philosopher.sendStateEvent(producer);

        // 3. Vérifier l'état et l'événement retourné
        State expectedState = State.THINKING.next();
        assertEquals(expectedState, philosopher.getState());
        assertNotNull(event);
        assertEquals("Socrate", event.name());
        assertEquals(expectedState, event.state());
        assertNotNull(event.time());

        // 4. Capturer et vérifier l'argument passé à producer.publish(...)
        ArgumentCaptor<PhilosopherStateEvent> captor = ArgumentCaptor.forClass(PhilosopherStateEvent.class);
        verify(producer).publish(captor.capture());
        assertEquals(event, captor.getValue());
    }
}
