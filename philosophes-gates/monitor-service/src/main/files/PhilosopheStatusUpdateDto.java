package com.philosophers;

import java.time.Instant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PhilosopheStatusUpdateDto(@NotBlank String philosopherId,
        @NotNull PhilosopherPossibleStatus status,
        @NotNull Instant changeTime) {
}
