package com.shodh.code.leaderboard;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shodh.code.ShodhACodeApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(classes = ShodhACodeApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class LeaderboardControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void leaderboardRanksParticipantsBySolvedAndPenalty() throws Exception {
        String correctPayload = """
                {
                  "contestId": "shodha-2025-sprint",
                  "problemId": "sum-basics",
                  "username": "alice",
                  "language": "java",
                  "sourceCode": "import java.io.*; import java.util.*; class Main { public static void main(String[] args) throws Exception { BufferedReader br = new BufferedReader(new InputStreamReader(System.in)); int n = Integer.parseInt(br.readLine().trim()); StringTokenizer st = new StringTokenizer(br.readLine()); long sum = 0; for (int i = 0; i < n; i++) { sum += Long.parseLong(st.nextToken()); } System.out.println(sum); } }"
                }
                """;

        mockMvc.perform(post("/api/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(correctPayload))
                .andExpect(status().isAccepted());

        String wrongPayload = """
                {
                  "contestId": "shodha-2025-sprint",
                  "problemId": "sum-basics",
                  "username": "bob",
                  "language": "java",
                  "sourceCode": "class Main { public static void main(String[] args) { System.out.println(0); } }"
                }
                """;

        mockMvc.perform(post("/api/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(wrongPayload))
                .andExpect(status().isAccepted());

        mockMvc.perform(post("/api/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(correctPayload.replace("\"alice\"", "\"bob\"")))
                .andExpect(status().isAccepted());

        mockMvc.perform(get("/api/contests/{contestId}/leaderboard", "shodha-2025-sprint"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.entries", notNullValue()))
                .andExpect(jsonPath("$.entries[0].username", is("alice")))
                .andExpect(jsonPath("$.entries[0].solved", is(1)))
                .andExpect(jsonPath("$.entries[1].username", is("bob")))
                .andExpect(jsonPath("$.entries[1].attemptsPerProblem['sum-basics']", is(1)))
                .andExpect(jsonPath("$.entries[0].solvedProblems", contains("sum-basics")))
                .andExpect(jsonPath("$.entries[1].solvedProblems", contains("sum-basics")));
    }
}
