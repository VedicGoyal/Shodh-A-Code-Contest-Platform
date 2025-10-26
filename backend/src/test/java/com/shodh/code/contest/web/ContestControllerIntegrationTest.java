package com.shodh.code.contest.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.shodh.code.ShodhACodeApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(classes = ShodhACodeApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ContestControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getContestReturnsContestWithProblems() throws Exception {
        mockMvc.perform(get("/api/contests/shodha-2025-sprint"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("shodha-2025-sprint"))
                .andExpect(jsonPath("$.problems[0].id").value("sum-basics"))
                .andExpect(jsonPath("$.problems[1].ordinal").value(2));
    }

    @Test
    void getContestReturns404WhenMissing() throws Exception {
        mockMvc.perform(get("/api/contests/unknown-contest"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Contest not found: unknown-contest"));
    }
}
