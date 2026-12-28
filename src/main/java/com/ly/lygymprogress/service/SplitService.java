package com.ly.lygymprogress.service;

import com.ly.lygymprogress.dto.SplitRequestDto;
import com.ly.lygymprogress.dto.SplitResponseDto;
import com.ly.lygymprogress.dto.SplitSessionRequestDto;
import com.ly.lygymprogress.exception.ResourceNotFoundException;
import com.ly.lygymprogress.mapper.SplitMapper;
import com.ly.lygymprogress.model.Exercises;
import com.ly.lygymprogress.model.SplitSession;
import com.ly.lygymprogress.model.Splits;
import com.ly.lygymprogress.repository.ExercisesRepository;
import com.ly.lygymprogress.repository.SplitsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SplitService {
    private final SplitsRepository splitsRepository;
    private final SplitMapper splitMapper;
    private final ExercisesRepository exercisesRepository;

    @Transactional(readOnly = true)
    public List<SplitResponseDto> findSplits() {
        return splitsRepository.findAll().stream().map(splitMapper::toDto).toList();
    }

    @Transactional
    public SplitResponseDto addSplit(SplitRequestDto dto) {
        Splits split = new Splits();
        split.setSplitName(dto.splitName().trim());
        split.setSessions(buildSessions(dto.sessions(), split));

        Splits saved = splitsRepository.save(split);
        return splitMapper.toDto(saved);
    }

    @Transactional
    public SplitResponseDto updateSplit(Long id, SplitRequestDto dto) {
        Splits existingSplit = splitsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Split not found"));

        existingSplit.setSplitName(dto.splitName().trim());
        existingSplit.getSessions().clear();
        existingSplit.getSessions().addAll(buildSessions(dto.sessions(), existingSplit));

        Splits saved = splitsRepository.save(existingSplit);
        return splitMapper.toDto(saved);
    }

    @Transactional
    public void deleteSplit(Long id) {
        Splits existingSplit = splitsRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Split not found"));

        splitsRepository.delete(existingSplit);
    }

    private List<SplitSession> buildSessions(List<SplitSessionRequestDto> sessionDtos, Splits split) {
        List<SplitSession> sessions = new ArrayList<>();
        if (sessionDtos == null) {
            return sessions;
        }
        for (SplitSessionRequestDto sessionDto : sessionDtos) {
            SplitSession session = new SplitSession();
            session.setSessionName(sessionDto.sessionName().trim());
            session.setExercises(findExercises(sessionDto.exerciseIds()));
            session.setSplit(split);
            sessions.add(session);
        }
        return sessions;
    }

    private List<Exercises> findExercises(List<Long> exerciseIds) {
        if (exerciseIds == null || exerciseIds.isEmpty()) {
            return new ArrayList<>();
        }

        Set<Long> uniqueIds = new LinkedHashSet<>(exerciseIds);
        List<Exercises> exercises = exercisesRepository.findAllById(uniqueIds);
        if (exercises.size() != uniqueIds.size()) {
            throw new ResourceNotFoundException("One or more exercises were not found");
        }

        Map<Long, Exercises> byId = exercises.stream()
                .collect(Collectors.toMap(Exercises::getId, Function.identity()));
        List<Exercises> ordered = new ArrayList<>(uniqueIds.size());
        for (Long exerciseId : uniqueIds) {
            ordered.add(byId.get(exerciseId));
        }
        return ordered;
    }
}
