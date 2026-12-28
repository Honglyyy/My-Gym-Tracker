package com.ly.lygymprogress.controller;

import com.ly.lygymprogress.dto.WorkoutSessionRequestDto;
import com.ly.lygymprogress.dto.WorkoutSessionResponseDto;
import com.ly.lygymprogress.service.WorkoutSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class WorkoutSessionController {
    private final WorkoutSessionService workoutSessionService;

    @GetMapping("/workout-sessions")
    public ResponseEntity<List<WorkoutSessionResponseDto>> findWorkoutSessions() {
        return ResponseEntity.ok(workoutSessionService.findWorkoutSessions());
    }

    @PostMapping("/workout-sessions")
    public ResponseEntity<WorkoutSessionResponseDto> addWorkoutSession(@Valid @RequestBody WorkoutSessionRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(workoutSessionService.addWorkoutSession(dto));
    }

    @PutMapping("/workout-sessions/{id}")
    public ResponseEntity<WorkoutSessionResponseDto> updateWorkoutSession(@PathVariable Long id, @Valid @RequestBody WorkoutSessionRequestDto dto) {
        return ResponseEntity.ok(workoutSessionService.updateWorkoutSession(id, dto));
    }

    @DeleteMapping("/workout-sessions/{id}")
    public ResponseEntity<Void> deleteWorkoutSession(@PathVariable Long id) {
        workoutSessionService.deleteWorkoutSession(id);
        return ResponseEntity.noContent().build();
    }
}
