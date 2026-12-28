package com.ly.lygymprogress.dto;

import lombok.Builder;

@Builder
public record UserWeightResponseDto(
        Long id,
        String username,
        Long age,
        Double weightBefore,
        Double weightAfter,
        Double height
) {
}
