package com.ly.lygymprogress.controller;

import com.ly.lygymprogress.dto.*;
import com.ly.lygymprogress.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class UserController {
    private final UserService userService;

    @GetMapping("/users")
    public ResponseEntity<List<UserResponseDto>> findUsers() {
        return ResponseEntity.ok(userService.findUsers());
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<UserWeightResponseDto> findUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findUserWithWeight(id));
    }

    @PostMapping("/users")
    public ResponseEntity<UserResponseDto> addUser(@Valid @RequestBody UserRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.addUser(dto));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<UserResponseDto> updateUser(@PathVariable Long id, @Valid @RequestBody UserRequestDto dto) {
        return ResponseEntity.ok(userService.updateUser(id, dto));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/users/{id}/weights")
    public ResponseEntity<List<WeightResponseDto>> findWeightHistory(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findWeightHistory(id));
    }

    @PostMapping("/users/weights")
    public ResponseEntity<UserWeightResponseDto> updateWeight(@Valid @RequestBody UserWeightRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.updateUserWeight(dto));
    }
}
