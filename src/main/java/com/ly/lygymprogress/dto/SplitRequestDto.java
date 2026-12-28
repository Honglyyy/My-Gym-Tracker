package com.ly.lygymprogress.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.util.List;

@Builder
public record SplitRequestDto(
        @NotBlank(message = "Split name is required")
        @Size(max = 120, message = "Split name must be at most 120 characters")
        String splitName,
        @NotNull(message = "Sessions list is required")
        @Valid
        List<SplitSessionRequestDto> sessions
) {
}
