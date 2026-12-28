package com.ly.lygymprogress.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class WorkoutSets {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Exercises exercise;

    @ManyToOne(fetch = FetchType.LAZY)
    private WorkoutSessions workoutSession;

    private String reps;
    private String weight;
}
