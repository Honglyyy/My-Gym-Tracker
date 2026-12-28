package com.ly.lygymprogress.service;

import com.ly.lygymprogress.dto.ExerciseRequestDto;
import com.ly.lygymprogress.dto.ExerciseResponseDto;
import com.ly.lygymprogress.exception.ResourceNotFoundException;
import com.ly.lygymprogress.mapper.ExerciseMapper;
import com.ly.lygymprogress.model.Exercises;
import com.ly.lygymprogress.model.MuscleGroups;
import com.ly.lygymprogress.model.MuscleGroupsEnum;
import com.ly.lygymprogress.model.SplitSession;
import com.ly.lygymprogress.repository.ExercisesRepository;
import com.ly.lygymprogress.repository.MuscleGroupsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExerciseService {
    private final ExercisesRepository exercisesRepository;
    private final ExerciseMapper exerciseMapper;
    private final MuscleGroupsRepository muscleGroupsRepository;

    @Transactional(readOnly = true)
    public List<ExerciseResponseDto> findExercises(MuscleGroupsEnum muscleGroup) {
        if (muscleGroup != null) {
            return exercisesRepository.findByMuscleGroup_MuscleGroups(muscleGroup)
                    .stream().map(exerciseMapper::toSummaryDto).toList();
        }
        return exercisesRepository.findAll().stream().map(exerciseMapper::toSummaryDto).toList();
    }

    @Transactional(readOnly = true)
    public ExerciseResponseDto findExerciseById(Long id) {
        return exercisesRepository.findById(id)
                .map(exerciseMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Exercise not found"));
    }

    @Transactional
    public ExerciseResponseDto addExercise(ExerciseRequestDto dto) {
        Exercises exercise = new Exercises();
        exercise.setExerciseName(dto.exerciseName().trim());

        if (dto.muscleGroupId() != null) {
            MuscleGroups muscleGroup = muscleGroupsRepository.findById(dto.muscleGroupId())
                    .orElseThrow(() -> new ResourceNotFoundException("Muscle group not found"));
            exercise.setMuscleGroup(muscleGroup);
        }

        return exerciseMapper.toSummaryDto(exercisesRepository.save(exercise));
    }

    @Transactional
    public ExerciseResponseDto updateExercise(Long id, ExerciseRequestDto dto) {
        Exercises exercise = exercisesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exercise not found"));

        if (dto.muscleGroupId() != null) {
            MuscleGroups muscleGroup = muscleGroupsRepository.findById(dto.muscleGroupId())
                    .orElseThrow(() -> new ResourceNotFoundException("Muscle group not found"));
            exercise.setMuscleGroup(muscleGroup);
        } else {
            exercise.setMuscleGroup(null);
        }

        exercise.setExerciseName(dto.exerciseName().trim());
        Exercises saved = exercisesRepository.save(exercise);
        return exerciseMapper.toSummaryDto(saved);
    }

    @Transactional
    public void deleteExercise(Long id) {
        Exercises exercise = exercisesRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exercise not found"));

        if (exercise.getSessions() != null) {
            for (SplitSession session : List.copyOf(exercise.getSessions())) {
                if (session.getExercises() != null) {
                    session.getExercises().remove(exercise);
                }
            }
            exercise.getSessions().clear();
        }

        exercisesRepository.delete(exercise);
    }
}
