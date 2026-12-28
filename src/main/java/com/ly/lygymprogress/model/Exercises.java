package com.ly.lygymprogress.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Exercises {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "exercise_name")
    private String exerciseName;

    @ManyToOne(fetch = FetchType.LAZY)
    private MuscleGroups muscleGroup;

    @ManyToMany(mappedBy = "exercises")
    private List<SplitSession> sessions = new ArrayList<>();

    @OneToMany(mappedBy = "exercise", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkoutSets> workoutSets = new ArrayList<>();
}
