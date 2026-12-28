package com.ly.lygymprogress;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class GymTrackerApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldSeedAllMuscleGroupsOnStartup() throws Exception {
        mockMvc.perform(get("/api/v1/muscle-groups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(13)));
    }

    @Test
    void shouldCreateUserReturnIdLogWeightAndDeleteSafely() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"Alex","age":25,"height":178.0}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.username").value("Alex"))
                .andReturn();

        Number userId = JsonPath.read(createResult.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post("/api/v1/users/weights")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userId":%d,"weightBefore":75.5,"weightAfter":75.0}
                                """.formatted(userId.longValue())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(userId.longValue()))
                .andExpect(jsonPath("$.weightAfter").value(75.0));

        mockMvc.perform(get("/api/v1/users/{id}/weights", userId.longValue()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(delete("/api/v1/users/{id}", userId.longValue()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/users/{id}", userId.longValue()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldSupportFullWorkoutFlowAtomicSetsUpdateAndSafeDeletes() throws Exception {
        MvcResult mgResult = mockMvc.perform(get("/api/v1/muscle-groups"))
                .andExpect(status().isOk())
                .andReturn();
        Number chestGroupId = JsonPath.read(mgResult.getResponse().getContentAsString(), "$[0].id");

        MvcResult ex1Result = mockMvc.perform(post("/api/v1/exercises")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"exerciseName":"Bench Press","muscleGroupId":%d}
                                """.formatted(chestGroupId.longValue())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn();
        Number ex1Id = JsonPath.read(ex1Result.getResponse().getContentAsString(), "$.id");

        // Update exercise with null muscleGroupId should succeed without NPE
        mockMvc.perform(put("/api/v1/exercises/{id}", ex1Id.longValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"exerciseName":"Flat Bench Press","muscleGroupId":null}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exerciseName").value("Flat Bench Press"));

        // Restore muscle group
        mockMvc.perform(put("/api/v1/exercises/{id}", ex1Id.longValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"exerciseName":"Flat Bench Press","muscleGroupId":%d}
                                """.formatted(chestGroupId.longValue())))
                .andExpect(status().isOk());

        // Create split with duplicate exerciseIds to verify deduplication
        MvcResult splitResult = mockMvc.perform(post("/api/v1/splits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "splitName": "Push Pull Legs",
                                  "sessions": [
                                    {"sessionName": "Push Day", "exerciseIds": [%d, %d]}
                                  ]
                                }
                                """.formatted(ex1Id.longValue(), ex1Id.longValue())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sessions[0].exercises", hasSize(1)))
                .andReturn();
        Number splitId = JsonPath.read(splitResult.getResponse().getContentAsString(), "$.id");

        // Create workout session atomically with initial sets
        MvcResult sessionResult = mockMvc.perform(post("/api/v1/workout-sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "splitId": %d,
                                  "sessionName": "Push Day",
                                  "sessionDate": "2026-12-28",
                                  "sets": [
                                    {"exerciseId": %d, "weight": "80", "reps": "8"},
                                    {"exerciseId": %d, "weight": "85", "reps": "6"}
                                  ]
                                }
                                """.formatted(splitId.longValue(), ex1Id.longValue(), ex1Id.longValue())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.workoutSets", hasSize(2)))
                .andExpect(jsonPath("$.exercises", hasSize(1)))
                .andReturn();
        Number sessionId = JsonPath.read(sessionResult.getResponse().getContentAsString(), "$.id");
        Number firstSetId = JsonPath.read(sessionResult.getResponse().getContentAsString(), "$.workoutSets[0].id");

        // Update and delete set via canonical /api/v1/workout-sets/{id}
        mockMvc.perform(put("/api/v1/workout-sets/{id}", firstSetId.longValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"exerciseId":%d,"workoutSessionId":%d,"weight":"82.5","reps":"10"}
                                """.formatted(ex1Id.longValue(), sessionId.longValue())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weight").value("82.5"))
                .andExpect(jsonPath("$.reps").value("10"));

        mockMvc.perform(delete("/api/v1/workout-sets/{id}", firstSetId.longValue()))
                .andExpect(status().isNoContent());

        // Delete exercise linked to split session (verifies @Transactional join-table cleanup)
        mockMvc.perform(delete("/api/v1/exercises/{id}", ex1Id.longValue()))
                .andExpect(status().isNoContent());

        // Delete split with existing workout session (verifies FK cascade safety)
        mockMvc.perform(delete("/api/v1/splits/{id}", splitId.longValue()))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn400OnValidationErrors() throws Exception {
        mockMvc.perform(post("/api/v1/exercises")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"exerciseName":"   "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.exerciseName").exists());

        mockMvc.perform(post("/api/v1/workout-sets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"exerciseId":1,"workoutSessionId":1,"weight":"abc","reps":"-5"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.weight").exists())
                .andExpect(jsonPath("$.fieldErrors.reps").exists());

        mockMvc.perform(get("/api/v1/muscle-groups"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(13))));
    }
}
