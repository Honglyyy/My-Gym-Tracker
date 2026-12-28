package com.ly.lygymprogress.dto;

import lombok.Builder;

@Builder
public record UserResponseDto(
        Long id,
        String username,
        Long age,
        Double height
) {
}
