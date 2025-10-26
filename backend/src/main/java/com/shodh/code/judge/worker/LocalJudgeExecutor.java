package com.shodh.code.judge.worker;

import com.shodh.code.contest.domain.TestCase;
import com.shodh.code.submission.domain.Submission;
import com.shodh.code.submission.domain.SubmissionVerdict;
import com.shodh.code.submission.queue.SubmissionQueuedEvent;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LocalJudgeExecutor implements JudgeExecutor {

    private static final Logger log = LoggerFactory.getLogger(LocalJudgeExecutor.class);
    private static final long EXECUTION_TIMEOUT_SECONDS = 5L;

    @Override
    public void execute(Submission submission, SubmissionQueuedEvent event) throws JudgeExecutionException {
        if (!"java".equalsIgnoreCase(submission.getLanguage())) {
            submission.markJudgeFailed("Unsupported language: " + submission.getLanguage());
            return;
        }

        Path workspace = null;
        try {
            workspace = Files.createTempDirectory("judge-" + submission.getId());
            Path sourceFile = workspace.resolve("Main.java");
            Files.writeString(sourceFile, submission.getSourceCode(), StandardCharsets.UTF_8);

            if (!compileSource(workspace, submission)) {
                return;
            }

            evaluateTestCases(workspace, submission);
        } catch (IOException ex) {
            throw new JudgeExecutionException("IO error during judging", ex);
        } finally {
            if (workspace != null) {
                cleanupWorkspace(workspace);
            }
        }
    }

    private boolean compileSource(Path workspace, Submission submission) {
        submission.markJudgeStarted();
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            submission.markJudgeFailed("Java compiler not available in runtime environment");
            return false;
        }

        Path sourceFile = workspace.resolve("Main.java");
        ByteArrayOutputStream errStream = new ByteArrayOutputStream();
        int result;
        try {
            result = compiler.run(null, null, errStream, sourceFile.toString(), "-d", workspace.toString());
        } catch (Exception ex) {
            submission.markCompilationError("Failed to compile submission: " + ex.getMessage());
            return false;
        }
        if (result != 0) {
            submission.markCompilationError(errStream.toString(StandardCharsets.UTF_8));
            return false;
        }
        return true;
    }

    private void evaluateTestCases(Path workspace, Submission submission) throws IOException, JudgeExecutionException {
        List<TestCase> testCases = submission.getProblem().getTestCases().stream()
                .sorted(Comparator.comparingInt(TestCase::getOrdinal))
                .collect(Collectors.toList());

        if (testCases.isEmpty()) {
            submission.markJudgeCompleted(SubmissionVerdict.ACCEPTED, 0L, null, "", "");
            return;
        }

        long totalTimeMs = 0L;
        StringBuilder stdoutBuilder = new StringBuilder();
        StringBuilder stderrBuilder = new StringBuilder();

        for (TestCase testCase : testCases) {
            ProcessBuilder builder = new ProcessBuilder("java", "-cp", workspace.toString(), "Main");
            builder.directory(workspace.toFile());
            Process process = builder.start();
            long start = System.nanoTime();

            try (OutputStreamWriter writer = new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8)) {
                writer.write(testCase.getInputData());
                writer.flush();
            }

            boolean finished;
            try {
                finished = process.waitFor(EXECUTION_TIMEOUT_SECONDS, TimeUnit.SECONDS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new JudgeExecutionException("Execution interrupted", ex);
            }

            if (!finished) {
                process.destroyForcibly();
                stderrBuilder.append("Time limit exceeded on case ").append(testCase.getOrdinal()).append('\n');
                submission.markJudgeCompleted(
                        SubmissionVerdict.TIME_LIMIT_EXCEEDED,
                        totalTimeMs,
                        null,
                        stdoutBuilder.toString(),
                        stderrBuilder.toString());
                return;
            }

            long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            totalTimeMs += durationMs;

            String stdout = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            String stderr = new String(process.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
            if (!stdout.isBlank()) {
                stdoutBuilder.append("[Case ").append(testCase.getOrdinal()).append("]\n").append(stdout);
            }
            if (!stderr.isBlank()) {
                stderrBuilder.append("[Case ").append(testCase.getOrdinal()).append("]\n").append(stderr);
            }

            if (process.exitValue() != 0) {
                submission.markJudgeCompleted(
                        SubmissionVerdict.RUNTIME_ERROR,
                        totalTimeMs,
                        null,
                        stdoutBuilder.toString(),
                        stderrBuilder.toString());
                return;
            }

            if (!normalize(stdout).equals(normalize(testCase.getExpectedOutput()))) {
                submission.markJudgeCompleted(
                        SubmissionVerdict.WRONG_ANSWER,
                        totalTimeMs,
                        null,
                        stdoutBuilder.toString(),
                        stderrBuilder.toString());
                return;
            }
        }

        submission.markJudgeCompleted(
                SubmissionVerdict.ACCEPTED,
                totalTimeMs,
                null,
                stdoutBuilder.toString(),
                stderrBuilder.toString());
    }

    private String normalize(String text) {
        return text == null ? "" : text.replace("\r", "").trim();
    }

    private void cleanupWorkspace(Path workspace) {
        try {
            Files.walk(workspace)
                    .sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException ex) {
                            log.warn("Failed to delete {}", path, ex);
                        }
                    });
        } catch (IOException ex) {
            log.warn("Failed to clean workspace {}", workspace, ex);
        }
    }
}
