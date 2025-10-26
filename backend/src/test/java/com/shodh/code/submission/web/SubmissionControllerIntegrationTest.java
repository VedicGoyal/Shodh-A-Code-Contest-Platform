package com.shodh.code.submission.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shodh.code.ShodhACodeApplication;
import org.hamcrest.Matchers;
import com.shodh.code.submission.domain.SubmissionRepository;
import com.shodh.code.submission.queue.SubmissionQueue;
import com.shodh.code.submission.queue.SubmissionQueuedEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(classes = ShodhACodeApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class SubmissionControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SubmissionRepository submissionRepository;

    @SpyBean
    private SubmissionQueue submissionQueue;

    @Test
    void submitReturnsAcceptedAndPersists() throws Exception {
        String payload = """
                {
                  "contestId": "shodha-2025-sprint",
                  "problemId": "sum-basics",
                  "username": "CoderOne",
                  "language": "JAVA",
                  "sourceCode": "import java.io.*; import java.util.*; class Main { public static void main(String[] args) throws Exception { BufferedReader br = new BufferedReader(new InputStreamReader(System.in)); int n = Integer.parseInt(br.readLine().trim()); StringTokenizer st = new StringTokenizer(br.readLine()); long sum = 0; for (int i = 0; i < n; i++) { sum += Long.parseLong(st.nextToken()); } System.out.println(sum); } }"
                }
                """;

        String responseBody = mockMvc
                .perform(post("/api/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.status").value(Matchers.isIn(new String[] {"PENDING", "QUEUED", "COMPLETED"})))
                .andExpect(jsonPath("$.verdict").value(Matchers.isIn(new String[] {"UNKNOWN", "ACCEPTED"})))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode json = objectMapper.readTree(responseBody);
        String submissionId = json.get("submissionId").asText();

        var saved = submissionRepository.findById(submissionId);
        assertThat(saved).isPresent();
        assertThat(saved.get().getLanguage()).isEqualTo("java");
        assertThat(saved.get().getStatus().name()).isEqualTo("COMPLETED");
        assertThat(saved.get().getExecutionTimeMs()).isNotNull();
        assertThat(saved.get().getVerdict().name()).isEqualTo("ACCEPTED");

        var captor = forClass(SubmissionQueuedEvent.class);
        verify(submissionQueue).enqueue(captor.capture());
        SubmissionQueuedEvent event = captor.getValue();
        assertThat(event.submissionId()).isEqualTo(submissionId);
        assertThat(event.problemId()).isEqualTo("sum-basics");
        assertThat(event.contestId()).isEqualTo("shodha-2025-sprint");

        mockMvc.perform(get("/api/submissions/{submissionId}", submissionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.verdict").value("ACCEPTED"))
                .andExpect(jsonPath("$.executionTimeMs").value(Matchers.greaterThan(0)))
                .andExpect(jsonPath("$.memoryKb").value(Matchers.anyOf(Matchers.nullValue(), Matchers.greaterThan(0))))
                .andExpect(jsonPath("$.contestId").value("shodha-2025-sprint"))
                .andExpect(jsonPath("$.problemId").value("sum-basics"));
    }

    @Test
    void submitReturnsNotFoundWhenContestMissing() throws Exception {
        String payload = """
                {
                  "contestId": "does-not-exist",
                  "problemId": "sum-basics",
                  "username": "CoderOne",
                  "language": "java",
                  "sourceCode": "print(42);"
                }
                """;

        mockMvc.perform(post("/api/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Contest not found: does-not-exist"));

        verify(submissionQueue, never()).enqueue(any());
    }

    @Test
    void submitReturnsBadRequestWhenProblemNotInContest() throws Exception {
        String payload = """
                {
                  "contestId": "shodha-2025-sprint",
                  "problemId": "unknown-problem",
                  "username": "CoderOne",
                  "language": "java",
                  "sourceCode": "print(42);"
                }
                """;

        mockMvc.perform(post("/api/submissions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Problem unknown-problem does not belong to contest shodha-2025-sprint"));

        verify(submissionQueue, never()).enqueue(any());
    }

    @Test
    void getSubmissionReturns404WhenMissing() throws Exception {
        mockMvc.perform(get("/api/submissions/{submissionId}", "missing-id"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Submission not found: missing-id"));
    }
}






