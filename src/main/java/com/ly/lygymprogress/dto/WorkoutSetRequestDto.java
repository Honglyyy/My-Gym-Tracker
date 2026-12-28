package com.ly.lygymprogress.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;

@Builder
public record WorkoutSetRequestDto(
        @NotNull(message = "Exercise ID is required")
        Long exerciseId,
        @NotNull(message = "Workout session ID is required")
        Long workoutSessionId,
        @NotBlank(message = "Reps is required")
        @Pattern(regexp = "^\\d+$", message = "Reps must be a whole number")
        String reps,
        @NotBlank(message = "Weight is required")
        @Pattern(regexp = "^\\d+(\\.\\d+)?$", message = "Weight must be a non-negative number")
        String weight
) {
}
