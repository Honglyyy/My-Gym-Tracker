package com.ly.lygymprogress.controller;

import com.ly.lygymprogress.dto.WorkoutSetRequestDto;
import com.ly.lygymprogress.dto.WorkoutSetResponseDto;
import com.ly.lygymprogress.service.WorkoutSetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/workout-sets")
public class WorkoutSetController {
    private final WorkoutSetService workoutSetService;

    @PostMapping
    public ResponseEntity<WorkoutSetResponseDto> addWorkoutSet(@Valid @RequestBody WorkoutSetRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workoutSetService.addWorkoutSet(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<WorkoutSetResponseDto> updateWorkoutSet(@PathVariable Long id, @Valid @RequestBody WorkoutSetRequestDto dto) {
        return ResponseEntity.ok(workoutSetService.updateWorkoutSet(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkoutSet(@PathVariable Long id) {
        workoutSetService.deleteWorkoutSet(id);
        return ResponseEntity.noContent().build();
    }
}
