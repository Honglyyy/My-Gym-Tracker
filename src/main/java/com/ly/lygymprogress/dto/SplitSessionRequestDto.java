package com.ly.lygymprogress.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.util.List;

@Builder
public record SplitSessionRequestDto(
        @NotBlank(message = "Session name is required")
        @Size(max = 120, message = "Session name must be at most 120 characters")
        String sessionName,
        List<Long> exerciseIds
) {
}
