package com.ly.lygymprogress.config;

import com.ly.lygymprogress.model.*;
import com.ly.lygymprogress.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Profile("local")
@Order(2)
@RequiredArgsConstructor
public class LocalDevDataSeeder implements CommandLineRunner {

    private final UsersRepository usersRepository;
    private final WeightsRepository weightsRepository;
    private final MuscleGroupsRepository muscleGroupsRepository;
    private final ExercisesRepository exercisesRepository;
    private final SplitsRepository splitsRepository;
    private final WorkoutSessionsRepository workoutSessionsRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (usersRepository.count() == 0) {
            Users demoUser = new Users();
            demoUser.setUsername("Ly");
            demoUser.setAge(23L);
            demoUser.setHeight(175.0);
            demoUser = usersRepository.save(demoUser);

            Weights initialWeight = new Weights();
            initialWeight.setUser(demoUser);
            initialWeight.setWeightBefore(72.4);
            initialWeight.setWeightAfter(72.0);
            weightsRepository.save(initialWeight);
        }

        if (exercisesRepository.count() == 0 && splitsRepository.count() == 0) {
            Map<MuscleGroupsEnum, MuscleGroups> groups = muscleGroupsRepository.findAll().stream()
                    .filter(mg -> mg.getMuscleGroups() != null)
                    .collect(Collectors.toMap(MuscleGroups::getMuscleGroups, Function.identity(), (a, b) -> a));

            Exercises bench = saveExercise("Bench Press", groups.get(MuscleGroupsEnum.CHEST));
            Exercises inclineDb = saveExercise("Incline Dumbbell Press", groups.get(MuscleGroupsEnum.CHEST));
            Exercises ohp = saveExercise("Overhead Press", groups.get(MuscleGroupsEnum.SHOULDER));
            Exercises tricepPushdown = saveExercise("Triceps Rope Pushdown", groups.get(MuscleGroupsEnum.TRICEPS));

            Exercises latPulldown = saveExercise("Lat Pulldown", groups.get(MuscleGroupsEnum.LATS));
            Exercises barbellRow = saveExercise("Barbell Row", groups.get(MuscleGroupsEnum.BACK));
            Exercises bicepCurl = saveExercise("Dumbbell Bicep Curl", groups.get(MuscleGroupsEnum.BICEPS));

            Exercises squat = saveExercise("Barbell Back Squat", groups.get(MuscleGroupsEnum.QUADS));
            Exercises rdl = saveExercise("Romanian Deadlift", groups.get(MuscleGroupsEnum.HAMSTRINGS));
            Exercises calfRaise = saveExercise("Standing Calf Raise", groups.get(MuscleGroupsEnum.CALVES));

            Splits ppl = new Splits();
            ppl.setSplitName("Push Pull Legs");

            SplitSession push = new SplitSession();
            push.setSessionName("Push Day");
            push.setSplit(ppl);
            push.setExercises(new ArrayList<>(List.of(bench, inclineDb, ohp, tricepPushdown)));

            SplitSession pull = new SplitSession();
            pull.setSessionName("Pull Day");
            pull.setSplit(ppl);
            pull.setExercises(new ArrayList<>(List.of(latPulldown, barbellRow, bicepCurl)));

            SplitSession legs = new SplitSession();
            legs.setSessionName("Leg Day");
            legs.setSplit(ppl);
            legs.setExercises(new ArrayList<>(List.of(squat, rdl, calfRaise)));

            ppl.setSessions(new ArrayList<>(List.of(push, pull, legs)));
            ppl = splitsRepository.save(ppl);

            WorkoutSessions sampleSession = new WorkoutSessions();
            sampleSession.setSplit(ppl);
            sampleSession.setSessionName("Push Day");
            sampleSession.setSessionDate(LocalDate.now().minusDays(2));

            sampleSession.getWorkoutSets().add(buildSet(bench, sampleSession, "80", "8"));
            sampleSession.getWorkoutSets().add(buildSet(bench, sampleSession, "80", "8"));
            sampleSession.getWorkoutSets().add(buildSet(inclineDb, sampleSession, "28", "10"));
            sampleSession.getWorkoutSets().add(buildSet(ohp, sampleSession, "45", "8"));
            workoutSessionsRepository.save(sampleSession);
        }
    }

    private Exercises saveExercise(String name, MuscleGroups group) {
        Exercises ex = new Exercises();
        ex.setExerciseName(name);
        ex.setMuscleGroup(group);
        return exercisesRepository.save(ex);
    }

    private WorkoutSets buildSet(Exercises exercise, WorkoutSessions session, String weight, String reps) {
        WorkoutSets set = new WorkoutSets();
        set.setExercise(exercise);
        set.setWorkoutSession(session);
        set.setWeight(weight);
        set.setReps(reps);
        return set;
    }
}
