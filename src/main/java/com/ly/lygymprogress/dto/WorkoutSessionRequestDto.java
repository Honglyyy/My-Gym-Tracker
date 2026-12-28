package com.ly.lygymprogress.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.time.LocalDate;
import java.util.List;

@Builder
public record WorkoutSessionRequestDto(
        @NotBlank(message = "Session name is required")
        @Size(max = 120, message = "Session name must be at most 120 characters")
        String sessionName,
        @NotNull(message = "Split ID is required")
        Long splitId,
        LocalDate sessionDate,
        @Valid
        List<WorkoutSetItemDto> sets
) {
}
