package com.ly.lygymprogress.controller;

import com.ly.lygymprogress.dto.SplitRequestDto;
import com.ly.lygymprogress.dto.SplitResponseDto;
import com.ly.lygymprogress.service.SplitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1")
public class SplitController {
    private final SplitService splitService;

    @GetMapping("/splits")
    public ResponseEntity<List<SplitResponseDto>> findSplits() {
        return ResponseEntity.ok(splitService.findSplits());
    }

    @PostMapping("/splits")
    public ResponseEntity<SplitResponseDto> addSplit(@Valid @RequestBody SplitRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(splitService.addSplit(dto));
    }

    @PutMapping("/splits/{id}")
    public ResponseEntity<SplitResponseDto> updateSplit(@PathVariable Long id, @Valid @RequestBody SplitRequestDto dto) {
        return ResponseEntity.ok(splitService.updateSplit(id, dto));
    }

    @DeleteMapping("/splits/{id}")
    public ResponseEntity<Void> deleteSplit(@PathVariable Long id) {
        splitService.deleteSplit(id);
        return ResponseEntity.noContent().build();
    }
}
