package com.ly.lygymprogress.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UserRequestDto(
        @NotBlank(message = "Username is required")
        @Size(max = 100, message = "Username must be at most 100 characters")
        String username,
        @Positive(message = "Age must be positive")
        Long age,
        @Positive(message = "Height must be positive")
        Double height
) {
}
