package com.ly.lygymprogress.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record ExerciseRequestDto(
        @NotBlank(message = "Exercise name is required")
        @Size(max = 120, message = "Exercise name must be at most 120 characters")
        String exerciseName,
        Long muscleGroupId
) {
}
