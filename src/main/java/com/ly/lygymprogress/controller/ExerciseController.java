package com.ly.lygymprogress.controller;

import com.ly.lygymprogress.dto.ExerciseRequestDto;
import com.ly.lygymprogress.dto.ExerciseResponseDto;
import com.ly.lygymprogress.dto.WorkoutSetRequestDto;
import com.ly.lygymprogress.dto.WorkoutSetResponseDto;
import com.ly.lygymprogress.model.MuscleGroupsEnum;
import com.ly.lygymprogress.service.ExerciseService;
import com.ly.lygymprogress.service.WorkoutSetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class ExerciseController {
    private final ExerciseService exerciseService;
    private final WorkoutSetService workoutSetService;

    @GetMapping("/exercises")
    public ResponseEntity<List<ExerciseResponseDto>> findExercises(@RequestParam(required = false) MuscleGroupsEnum muscleGroup) {
        return ResponseEntity.ok(exerciseService.findExercises(muscleGroup));
    }

    @GetMapping("/exercises/{id}/history")
    public ResponseEntity<ExerciseResponseDto> getExerciseHistory(@PathVariable Long id) {
        return ResponseEntity.ok(exerciseService.findExerciseById(id));
    }

    @PostMapping("/exercises")
    public ResponseEntity<ExerciseResponseDto> addExercise(@Valid @RequestBody ExerciseRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(exerciseService.addExercise(dto));
    }

    @PutMapping("/exercises/{id}")
    public ResponseEntity<ExerciseResponseDto> updateExercise(@PathVariable Long id, @Valid @RequestBody ExerciseRequestDto dto) {
        return ResponseEntity.ok(exerciseService.updateExercise(id, dto));
    }

    @DeleteMapping("/exercises/{id}")
    public ResponseEntity<Void> deleteExercise(@PathVariable Long id) {
        exerciseService.deleteExercise(id);
        return ResponseEntity.noContent().build();
    }

    // Legacy aliases retained for older cached clients; canonical endpoints live under /api/v1/workout-sets
    @PostMapping("/exercises/sets")
    public ResponseEntity<WorkoutSetResponseDto> addWorkoutSet(@Valid @RequestBody WorkoutSetRequestDto workoutSetRequestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workoutSetService.addWorkoutSet(workoutSetRequestDto));
    }

    @PutMapping("/exercises/sets/{id}")
    public ResponseEntity<WorkoutSetResponseDto> updateWorkoutSet(@PathVariable Long id, @Valid @RequestBody WorkoutSetRequestDto workoutSetRequestDto) {
        return ResponseEntity.ok(workoutSetService.updateWorkoutSet(id, workoutSetRequestDto));
    }

    @DeleteMapping("/exercises/sets/{id}")
    public ResponseEntity<Void> deleteWorkoutSet(@PathVariable Long id) {
        workoutSetService.deleteWorkoutSet(id);
        return ResponseEntity.noContent().build();
    }
}
