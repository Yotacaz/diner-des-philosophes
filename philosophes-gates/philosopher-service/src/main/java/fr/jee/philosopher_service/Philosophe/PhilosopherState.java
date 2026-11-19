package fr.jee.philosopher_service.Philosophe;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;
import java.util.Objects;

public record PhilosopherState(Philosopher philosopher, State state, Instant timestamp) {

    public PhilosopherState {
        Objects.requireNonNull(philosopher, "L'état ne peut pas être null");
        Objects.requireNonNull(state, "L'état ne peut pas être null");
        Objects.requireNonNull(timestamp, "Le timestamp ne peut pas être null");
    }

    public PhilosopherState(Philosopher philosopher){
        this(
            philosopher,
            Objects.requireNonNull(philosopher, "Le philosophe ne peut pas être null").getState(),
            Instant.now());
    }

    public static PhilosopherState nextCurrentState(Philosopher philosopher){
        return new PhilosopherState(philosopher, philosopher.nextState(), Instant.now());
    }

}
