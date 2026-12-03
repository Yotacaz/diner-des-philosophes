package fr.jee.philosopher_service.philosophe;

import java.time.Instant;
import java.util.Objects;

public record PhilosopherStateEvent(
        //lombok
        String name,
        State state,
        Instant time
) {
    public PhilosopherStateEvent {
        Objects.requireNonNull(name, "Le nom ne peut pas être null");
        Objects.requireNonNull(state, "L'état ne peut pas être null");
        Objects.requireNonNull(time, "Le time ne peut pas être null");
    }

}
