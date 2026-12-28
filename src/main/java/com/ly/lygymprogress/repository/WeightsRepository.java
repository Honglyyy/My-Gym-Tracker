package com.ly.lygymprogress.repository;

import com.ly.lygymprogress.model.Weights;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WeightsRepository extends JpaRepository<Weights, Long> {
    Optional<Weights> findTopByUser_IdOrderByCreatedAtDescIdDesc(Long userId);
    List<Weights> findAllByUser_IdOrderByCreatedAtDescIdDesc(Long userId);
}
