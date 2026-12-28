package com.ly.lygymprogress.service;

import com.ly.lygymprogress.dto.WorkoutSetRequestDto;
import com.ly.lygymprogress.dto.WorkoutSetResponseDto;
import com.ly.lygymprogress.exception.BadRequestException;
import com.ly.lygymprogress.exception.ResourceNotFoundException;
import com.ly.lygymprogress.mapper.WorkoutSetMapper;
import com.ly.lygymprogress.model.Exercises;
import com.ly.lygymprogress.model.WorkoutSessions;
import com.ly.lygymprogress.model.WorkoutSets;
import com.ly.lygymprogress.repository.ExercisesRepository;
import com.ly.lygymprogress.repository.WorkoutSessionsRepository;
import com.ly.lygymprogress.repository.WorkoutSetsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WorkoutSetService {
    private final WorkoutSetsRepository workoutSetsRepository;
    private final ExercisesRepository exercisesRepository;
    private final WorkoutSessionsRepository workoutSessionsRepository;
    private final WorkoutSetMapper workoutSetMapper;

    @Transactional
    public WorkoutSetResponseDto addWorkoutSet(WorkoutSetRequestDto dto) {
        Exercises exercise = exercisesRepository.findById(dto.exerciseId())
                .orElseThrow(() -> new ResourceNotFoundException("Exercise not found"));
        WorkoutSessions workoutSession = workoutSessionsRepository.findById(dto.workoutSessionId())
                .orElseThrow(() -> new ResourceNotFoundException("Workout session not found"));

        validateExerciseBelongsToSessionSplit(workoutSession, exercise);

        WorkoutSets workoutSet = new WorkoutSets();
        workoutSet.setExercise(exercise);
        workoutSet.setWorkoutSession(workoutSession);
        workoutSet.setReps(dto.reps().trim());
        workoutSet.setWeight(dto.weight().trim());

        WorkoutSets savedSet = workoutSetsRepository.save(workoutSet);
        return workoutSetMapper.toDto(savedSet);
    }

    @Transactional
    public WorkoutSetResponseDto updateWorkoutSet(Long id, WorkoutSetRequestDto dto) {
        WorkoutSets workoutSet = workoutSetsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workout set not found"));

        if (dto.exerciseId() != null && (workoutSet.getExercise() == null
                || !dto.exerciseId().equals(workoutSet.getExercise().getId()))) {
            Exercises newExercise = exercisesRepository.findById(dto.exerciseId())
                    .orElseThrow(() -> new ResourceNotFoundException("Exercise not found"));
            validateExerciseBelongsToSessionSplit(workoutSet.getWorkoutSession(), newExercise);
            workoutSet.setExercise(newExercise);
        }

        workoutSet.setReps(dto.reps().trim());
        workoutSet.setWeight(dto.weight().trim());
        WorkoutSets saved = workoutSetsRepository.save(workoutSet);
        return workoutSetMapper.toDto(saved);
    }

    @Transactional
    public void deleteWorkoutSet(Long id) {
        WorkoutSets workoutSet = workoutSetsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workout set not found"));
        workoutSetsRepository.delete(workoutSet);
    }

    private void validateExerciseBelongsToSessionSplit(WorkoutSessions workoutSession, Exercises exercise) {
        boolean exerciseBelongsToSplit = workoutSession != null
                && workoutSession.getSplit() != null
                && workoutSession.getSplit().getSessions() != null
                && workoutSession.getSplit().getSessions().stream()
                .filter(session -> session.getExercises() != null)
                .flatMap(session -> session.getExercises().stream())
                .anyMatch(splitExercise -> splitExercise.getId().equals(exercise.getId()));

        if (!exerciseBelongsToSplit) {
            throw new BadRequestException("Exercise is not part of this workout session's split");
        }
    }
}
