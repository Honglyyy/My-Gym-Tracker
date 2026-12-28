package com.ly.lygymprogress.service;

import com.ly.lygymprogress.dto.WorkoutSessionRequestDto;
import com.ly.lygymprogress.dto.WorkoutSessionResponseDto;
import com.ly.lygymprogress.dto.WorkoutSetItemDto;
import com.ly.lygymprogress.exception.BadRequestException;
import com.ly.lygymprogress.exception.ResourceNotFoundException;
import com.ly.lygymprogress.mapper.WorkoutSessionMapper;
import com.ly.lygymprogress.model.Exercises;
import com.ly.lygymprogress.model.Splits;
import com.ly.lygymprogress.model.WorkoutSessions;
import com.ly.lygymprogress.model.WorkoutSets;
import com.ly.lygymprogress.repository.ExercisesRepository;
import com.ly.lygymprogress.repository.SplitsRepository;
import com.ly.lygymprogress.repository.WorkoutSessionsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WorkoutSessionService {
    private final WorkoutSessionsRepository workoutSessionsRepository;
    private final WorkoutSessionMapper workoutSessionMapper;
    private final SplitsRepository splitsRepository;
    private final ExercisesRepository exercisesRepository;

    @Transactional(readOnly = true)
    public List<WorkoutSessionResponseDto> findWorkoutSessions() {
        return workoutSessionsRepository.findAllByOrderBySessionDateDescIdDesc()
                .stream()
                .map(workoutSessionMapper::toDto)
                .toList();
    }

    @Transactional
    public WorkoutSessionResponseDto addWorkoutSession(WorkoutSessionRequestDto dto) {
        Splits split = splitsRepository.findById(dto.splitId())
                .orElseThrow(() -> new ResourceNotFoundException("Split not found"));

        WorkoutSessions workoutSession = new WorkoutSessions();
        workoutSession.setSessionName(dto.sessionName().trim());
        workoutSession.setSessionDate(dto.sessionDate() != null ? dto.sessionDate() : LocalDate.now());
        workoutSession.setSplit(split);

        if (dto.sets() != null && !dto.sets().isEmpty()) {
            Set<Long> requestedExerciseIds = dto.sets().stream()
                    .map(WorkoutSetItemDto::exerciseId)
                    .collect(Collectors.toSet());

            Map<Long, Exercises> exercisesById = exercisesRepository.findAllById(requestedExerciseIds).stream()
                    .collect(Collectors.toMap(Exercises::getId, Function.identity()));

            if (exercisesById.size() != requestedExerciseIds.size()) {
                throw new ResourceNotFoundException("One or more exercises were not found");
            }

            Set<Long> splitExerciseIds = split.getSessions() == null
                    ? Set.of()
                    : split.getSessions().stream()
                    .filter(s -> s.getExercises() != null)
                    .flatMap(s -> s.getExercises().stream())
                    .map(Exercises::getId)
                    .collect(Collectors.toSet());

            for (WorkoutSetItemDto setDto : dto.sets()) {
                if (!splitExerciseIds.contains(setDto.exerciseId())) {
                    throw new BadRequestException("Exercise is not part of this workout session's split");
                }
                WorkoutSets workoutSet = new WorkoutSets();
                workoutSet.setExercise(exercisesById.get(setDto.exerciseId()));
                workoutSet.setWorkoutSession(workoutSession);
                workoutSet.setReps(setDto.reps().trim());
                workoutSet.setWeight(setDto.weight().trim());
                workoutSession.getWorkoutSets().add(workoutSet);
            }
        }

        WorkoutSessions saved = workoutSessionsRepository.save(workoutSession);
        return workoutSessionMapper.toDto(saved);
    }

    @Transactional
    public WorkoutSessionResponseDto updateWorkoutSession(Long id, WorkoutSessionRequestDto dto) {
        WorkoutSessions workoutSession = workoutSessionsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workout session not found"));
        Splits split = splitsRepository.findById(dto.splitId())
                .orElseThrow(() -> new ResourceNotFoundException("Split not found"));
        workoutSession.setSessionName(dto.sessionName().trim());
        workoutSession.setSessionDate(dto.sessionDate() != null ? dto.sessionDate() : workoutSession.getSessionDate());
        workoutSession.setSplit(split);

        WorkoutSessions saved = workoutSessionsRepository.save(workoutSession);
        return workoutSessionMapper.toDto(saved);
    }

    @Transactional
    public void deleteWorkoutSession(Long id) {
        WorkoutSessions workoutSession = workoutSessionsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workout session not found"));
        workoutSessionsRepository.delete(workoutSession);
    }
}
