package com.ly.lygymprogress.service;

import com.ly.lygymprogress.dto.*;
import com.ly.lygymprogress.exception.ResourceNotFoundException;
import com.ly.lygymprogress.model.Users;
import com.ly.lygymprogress.model.Weights;
import com.ly.lygymprogress.repository.UsersRepository;
import com.ly.lygymprogress.repository.WeightsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UsersRepository usersRepository;
    private final WeightsRepository weightsRepository;

    @Transactional(readOnly = true)
    public List<UserResponseDto> findUsers() {
        return usersRepository.findAll().stream()
                .map(user -> UserResponseDto.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .age(user.getAge())
                        .height(user.getHeight())
                        .build())
                .toList();
    }

    @Transactional
    public UserResponseDto addUser(UserRequestDto request) {
        Users user = new Users();
        user.setUsername(request.username().trim());
        user.setAge(request.age());
        user.setHeight(request.height());
        Users savedUser = usersRepository.save(user);

        return UserResponseDto.builder()
                .id(savedUser.getId())
                .username(savedUser.getUsername())
                .age(savedUser.getAge())
                .height(savedUser.getHeight())
                .build();
    }

    @Transactional
    public UserResponseDto updateUser(Long id, UserRequestDto request) {
        Users user = usersRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setUsername(request.username().trim());
        user.setAge(request.age());
        user.setHeight(request.height());
        Users savedUser = usersRepository.save(user);
        return UserResponseDto.builder()
                .id(savedUser.getId())
                .username(savedUser.getUsername())
                .age(savedUser.getAge())
                .height(savedUser.getHeight())
                .build();
    }

    @Transactional
    public void deleteUser(Long id) {
        Users user = usersRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        usersRepository.delete(user);
    }

    @Transactional(readOnly = true)
    public UserWeightResponseDto findUserWithWeight(Long id) {
        Users user = usersRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Weights latestWeight = weightsRepository
                .findTopByUser_IdOrderByCreatedAtDescIdDesc(id)
                .orElse(null);

        return UserWeightResponseDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .age(user.getAge())
                .weightBefore(latestWeight != null ? latestWeight.getWeightBefore() : null)
                .weightAfter(latestWeight != null ? latestWeight.getWeightAfter() : null)
                .height(user.getHeight())
                .build();
    }

    @Transactional
    public UserWeightResponseDto updateUserWeight(UserWeightRequestDto dto) {
        Users existingUser = usersRepository.findById(dto.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Weights weight = new Weights();
        weight.setWeightBefore(dto.weightBefore());
        weight.setWeightAfter(dto.weightAfter());
        weight.setUser(existingUser);

        weightsRepository.save(weight);

        return UserWeightResponseDto.builder()
                .id(existingUser.getId())
                .username(existingUser.getUsername())
                .age(existingUser.getAge())
                .weightBefore(weight.getWeightBefore())
                .weightAfter(weight.getWeightAfter())
                .height(existingUser.getHeight())
                .build();
    }

    @Transactional(readOnly = true)
    public List<WeightResponseDto> findWeightHistory(Long userId) {
        if (!usersRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found");
        }
        return weightsRepository.findAllByUser_IdOrderByCreatedAtDescIdDesc(userId).stream()
                .map(weight -> WeightResponseDto.builder()
                        .id(weight.getId())
                        .weightBefore(weight.getWeightBefore())
                        .weightAfter(weight.getWeightAfter())
                        .createdAt(weight.getCreatedAt())
                        .build())
                .toList();
    }
}
