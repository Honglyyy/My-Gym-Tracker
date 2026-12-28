package com.ly.lygymprogress.mapper;

import com.ly.lygymprogress.dto.SplitResponseDto;
import com.ly.lygymprogress.dto.SplitSessionResponseDto;
import com.ly.lygymprogress.model.SplitSession;
import com.ly.lygymprogress.model.Splits;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
@RequiredArgsConstructor
public class SplitMapper {
    private final WorkoutSessionMapper workoutSessionMapper;
    private final ExerciseMapper exerciseMapper;

    public SplitResponseDto toDto(Splits split) {
        return SplitResponseDto.builder()
                .id(split.getId())
                .splitName(split.getSplitName())
                .sessions(split.getSessions() != null
                        ? split.getSessions().stream().map(this::toSessionDto).toList()
                        : Collections.emptyList())
                .workoutSessions(split.getWorkoutSessions() != null
                        ? split.getWorkoutSessions().stream().map(workoutSessionMapper::toDto).toList()
                        : Collections.emptyList())
                .build();
    }

    private SplitSessionResponseDto toSessionDto(SplitSession session) {
        return SplitSessionResponseDto.builder()
                .id(session.getId())
                .sessionName(session.getSessionName())
                .exercises(session.getExercises() != null
                        ? session.getExercises().stream().map(exerciseMapper::toSummaryDto).toList()
                        : Collections.emptyList())
                .build();
    }
}
