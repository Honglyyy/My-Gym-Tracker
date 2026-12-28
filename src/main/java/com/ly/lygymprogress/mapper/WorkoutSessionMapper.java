package com.ly.lygymprogress.mapper;

import com.ly.lygymprogress.dto.ExerciseResponseDto;
import com.ly.lygymprogress.dto.WorkoutSessionResponseDto;
import com.ly.lygymprogress.model.Exercises;
import com.ly.lygymprogress.model.WorkoutSessions;
import com.ly.lygymprogress.model.WorkoutSets;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class WorkoutSessionMapper {
    private final ExerciseMapper exerciseMapper;
    private final WorkoutSetMapper workoutSetMapper;

    public WorkoutSessionResponseDto toDto(WorkoutSessions workoutSession) {
        Map<Long, ExerciseResponseDto> exercisesById = new LinkedHashMap<>();

        if (workoutSession.getSplit() != null && workoutSession.getSplit().getSessions() != null) {
            workoutSession.getSplit().getSessions().stream()
                    .filter(s -> Objects.equals(s.getSessionName(), workoutSession.getSessionName()))
                    .findFirst()
                    .ifPresent(splitSession -> {
                        if (splitSession.getExercises() != null) {
                            for (Exercises exercise : splitSession.getExercises()) {
                                if (exercise != null && exercise.getId() != null) {
                                    exercisesById.putIfAbsent(exercise.getId(), exerciseMapper.toSummaryDto(exercise));
                                }
                            }
                        }
                    });
        }

        if (workoutSession.getWorkoutSets() != null) {
            for (WorkoutSets set : workoutSession.getWorkoutSets()) {
                Exercises exercise = set.getExercise();
                if (exercise != null && exercise.getId() != null) {
                    exercisesById.putIfAbsent(exercise.getId(), exerciseMapper.toSummaryDto(exercise));
                }
            }
        }

        return WorkoutSessionResponseDto.builder()
                .id(workoutSession.getId())
                .sessionName(workoutSession.getSessionName())
                .splitId(workoutSession.getSplit() != null ? workoutSession.getSplit().getId() : null)
                .sessionDate(workoutSession.getSessionDate())
                .exercises(List.copyOf(exercisesById.values()))
                .workoutSets(workoutSession.getWorkoutSets() != null
                        ? workoutSession.getWorkoutSets().stream().map(workoutSetMapper::toDto).toList()
                        : Collections.emptyList())
                .build();
    }
}
