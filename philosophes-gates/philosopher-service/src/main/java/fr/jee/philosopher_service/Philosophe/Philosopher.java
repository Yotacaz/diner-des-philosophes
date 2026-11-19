package fr.jee.philosopher_service.Philosophe;

import java.time.Instant;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonValue;

import fr.jee.philosopher_service.PhilosopherStateProducer;

public class Philosopher {
    private final String name;
    private State state;

    public Philosopher(String name,State state){
        this.name = name;
        this.state = state;
    }

    public PhilosopherStateEvent sendStateEvent(PhilosopherStateProducer producer) {
        Objects.requireNonNull(producer, "Le producer ne peut pas être null");
        PhilosopherStateEvent nextEvent = nextEvent();
        producer.publish(nextEvent);
        return nextEvent;
    }

    public PhilosopherStateEvent nextEvent() {
        return new PhilosopherStateEvent(name, this.nextState(), Instant.now());
    }

    public State nextState(){
        state = state.next();
        return state; 
    }

    public State getState(){
        return state;
    }

    @JsonValue 
    public String getName(){
        return name;
    }
}
