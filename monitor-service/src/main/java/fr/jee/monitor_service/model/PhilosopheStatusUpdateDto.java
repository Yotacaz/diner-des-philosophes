package fr.jee.monitor_service.model;

import java.time.Instant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PhilosopheStatusUpdateDto(@NotBlank String name,
                @NotNull PhilosopherPossibleStatus state,
                @NotNull Instant time) {
}
