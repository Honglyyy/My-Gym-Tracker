package com.ly.lygymprogress.config;

import com.ly.lygymprogress.model.MuscleGroups;
import com.ly.lygymprogress.model.MuscleGroupsEnum;
import com.ly.lygymprogress.repository.MuscleGroupsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Order(1)
@RequiredArgsConstructor
public class MuscleGroupDataSeeder implements CommandLineRunner {

    private final MuscleGroupsRepository muscleGroupsRepository;

    @Override
    @Transactional
    public void run(String... args) {
        Set<MuscleGroupsEnum> existing = muscleGroupsRepository.findAll().stream()
                .map(MuscleGroups::getMuscleGroups)
                .filter(mg -> mg != null)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(MuscleGroupsEnum.class)));

        for (MuscleGroupsEnum group : MuscleGroupsEnum.values()) {
            if (!existing.contains(group)) {
                MuscleGroups entity = new MuscleGroups();
                entity.setMuscleGroups(group);
                muscleGroupsRepository.save(entity);
            }
        }
    }
}
