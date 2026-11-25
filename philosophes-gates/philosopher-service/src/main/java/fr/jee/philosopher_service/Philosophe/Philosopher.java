package fr.jee.philosopher_service.Philosophe;

import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import fr.jee.philosopher_service.PhilosopherStateProducer;
import fr.jee.philosopher_service.config.PhilosopherProperties;

@Component
public class Philosopher {
    private static final Logger log = LoggerFactory.getLogger(Philosopher.class);
    private final String name;
    private State state;
    private final PhilosopherStateProducer stateProducer;

    @Autowired
    public Philosopher(PhilosopherProperties properties, PhilosopherStateProducer stateProducer) {
        this.name = properties.getThisPhilosopherName();
        this.state = State.THINKING;
        this.stateProducer = stateProducer;
    }

    public Philosopher(String name, State state, PhilosopherStateProducer stateProducer) {
        this.name = name;
        this.state = state;
        this.stateProducer = stateProducer;
    }

    public void vivre() {
        while (true) {
            long sleepTime = entre(3000, 10000);
            try {
                Thread.sleep(sleepTime);
                sendStateEvent(stateProducer);
            } catch (InterruptedException _) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public static long entre(long minMillis, long maxMillis) {
        return ThreadLocalRandom.current().nextLong(minMillis, maxMillis + 1);
    }

    public synchronized PhilosopherStateEvent sendStateEvent(PhilosopherStateProducer producer) {
        Objects.requireNonNull(producer, "Le producer ne peut pas être null");
        PhilosopherStateEvent nextEvent = nextEvent();
        if (log.isInfoEnabled()) {
            log.info(nextEvent.toString());
        }
        producer.publish(nextEvent).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Erreur d'envoi Kafka pour {} ", this.name, ex);
            }
        });
        return nextEvent;
    }

    public synchronized PhilosopherStateEvent nextEvent() {
        return new PhilosopherStateEvent(name, this.nextState(), Instant.now());
    }

    public synchronized State nextState() {
        state = state.next();
        return state;
    }

    public synchronized State getState() {
        return state;
    }

    public String getName() {
        return name;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void start() {
        // this listener runs on the "main" thread: never loop here
        Thread.ofPlatform()
                .name("th-philosophe-" + this.name)
                .daemon()
                .start(this::vivre);
    }
}
