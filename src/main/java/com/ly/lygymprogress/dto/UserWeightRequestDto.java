package com.ly.lygymprogress.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UserWeightRequestDto(
        @NotNull(message = "Weight before is required")
        @Positive(message = "Weight before must be positive")
        Double weightBefore,
        @NotNull(message = "Weight after is required")
        @Positive(message = "Weight after must be positive")
        Double weightAfter,
        @NotNull(message = "User ID is required")
        Long userId
) {
}
