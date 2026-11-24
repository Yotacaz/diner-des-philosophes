package fr.jee.philosopher_service.Philosophe;

import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.jee.philosopher_service.PhilosopherStateProducer;

public class Philosopher {
    private static final Logger log = LoggerFactory.getLogger(Philosopher.class);
    private final String name;
    private State state;
    private final PhilosopherStateProducer stateProducer;

    public Philosopher(String name,State state, PhilosopherStateProducer stateProducer){
        this.name = name;
        this.state = state;
        this.stateProducer = stateProducer;
    }

    public void vivre(){
        while(true){
            long sleepTime = entre(3000,10000);
            try{
                Thread.sleep(sleepTime);
                sendStateEvent(stateProducer);
            }
            catch(InterruptedException _){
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
        producer.publish(nextEvent).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("Erreur d'envoi Kafka pour {} ",this.name,ex);
            }
        });
        return nextEvent;
    }

    public synchronized PhilosopherStateEvent nextEvent() {
        return new PhilosopherStateEvent(name, this.nextState(), Instant.now());
    }

    public synchronized State nextState(){
        state = state.next();
        return state; 
    }

    public synchronized State getState(){
        return state;
    }

    public String getName(){
        return name;
    }
}
