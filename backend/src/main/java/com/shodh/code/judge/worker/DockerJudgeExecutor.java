package com.shodh.code.judge.worker;

import com.shodh.code.contest.domain.TestCase;
import com.shodh.code.judge.config.JudgeProperties.Docker;
import com.shodh.code.submission.domain.Submission;
import com.shodh.code.submission.domain.SubmissionVerdict;
import com.shodh.code.submission.queue.SubmissionQueuedEvent;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Executes submissions inside a Docker container using the judge image.
 * Only Java is supported for the MVP and mirrors the logic of {@link LocalJudgeExecutor}.
 */
public class DockerJudgeExecutor implements JudgeExecutor {

    private static final Logger log = LoggerFactory.getLogger(DockerJudgeExecutor.class);

    private final Docker docker;

    public DockerJudgeExecutor(Docker docker) {
        this.docker = docker;
    }

    @Override
    public void execute(Submission submission, SubmissionQueuedEvent event) throws JudgeExecutionException {
        if (!"java".equalsIgnoreCase(submission.getLanguage())) {
            submission.markJudgeFailed("Unsupported language for Docker executor: " + submission.getLanguage());
            return;
        }

        ensureDockerAvailable();

        Path workspace = null;
        try {
            workspace = Files.createTempDirectory("judge-" + submission.getId());
            Path sourceFile = workspace.resolve("Main.java");
            Files.writeString(sourceFile, submission.getSourceCode(), StandardCharsets.UTF_8);

            if (!compile(workspace, submission)) {
                return;
            }
            runTests(workspace, submission);
        } catch (IOException ex) {
            throw new JudgeExecutionException("Docker judge IO failure", ex);
        } finally {
            if (workspace != null) {
                cleanup(workspace);
            }
        }
    }

    private boolean compile(Path workspace, Submission submission) throws JudgeExecutionException {
        submission.markJudgeStarted();
        List<String> command = baseDockerCommand(workspace, false, false);
        command.addAll(List.of(
                "/bin/bash",
                "-lc",
                "javac Main.java"));

        ExecutionResult result = runCommand(command, null, Duration.ofSeconds(docker.getCompileTimeoutSeconds()));
        if (result.exitCode() != 0) {
            submission.markCompilationError(result.stderr());
            return false;
        }
        return true;
    }

    private void runTests(Path workspace, Submission submission) throws IOException, JudgeExecutionException {
        List<TestCase> testCases = submission.getProblem().getTestCases().stream()
                .sorted(Comparator.comparingInt(TestCase::getOrdinal))
                .collect(Collectors.toList());

        if (testCases.isEmpty()) {
            submission.markJudgeCompleted(SubmissionVerdict.ACCEPTED, 0L, null, "", "");
            return;
        }

        long totalTimeMs = 0;
        StringBuilder stdoutBuilder = new StringBuilder();
        StringBuilder stderrBuilder = new StringBuilder();

        for (TestCase testCase : testCases) {
            List<String> command = baseDockerCommand(workspace, true, true);
            command.addAll(List.of(
                    "/bin/bash",
                    "-lc",
                    "java Main"));

            ExecutionResult result = runCommand(
                    command, testCase.getInputData(), Duration.ofSeconds(docker.getRunTimeoutSeconds()));

            if (!result.finished()) {
                stderrBuilder.append("Time limit exceeded on case ").append(testCase.getOrdinal()).append('\n');
                submission.markJudgeCompleted(
                        SubmissionVerdict.TIME_LIMIT_EXCEEDED,
                        totalTimeMs,
                        null,
                        stdoutBuilder.toString(),
                        stderrBuilder.toString());
                return;
            }

            totalTimeMs += result.durationMs();

            if (!result.stdout().isBlank()) {
                stdoutBuilder.append("[Case ").append(testCase.getOrdinal()).append("]\n").append(result.stdout());
            }
            if (!result.stderr().isBlank()) {
                stderrBuilder.append("[Case ").append(testCase.getOrdinal()).append("]\n").append(result.stderr());
            }

            if (result.exitCode() != 0) {
                submission.markJudgeCompleted(
                        SubmissionVerdict.RUNTIME_ERROR,
                        totalTimeMs,
                        null,
                        stdoutBuilder.toString(),
                        stderrBuilder.toString());
                return;
            }

            if (!normalize(result.stdout()).equals(normalize(testCase.getExpectedOutput()))) {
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

    private List<String> baseDockerCommand(Path workspace, boolean interactive, boolean readOnly) {
        List<String> cmd = new java.util.ArrayList<>();
        cmd.add(docker.getBinary());
        cmd.add("run");
        cmd.add("--rm");
        if (interactive) {
            cmd.add("-i");
        }
        if (docker.getUser() != null && !docker.getUser().isBlank()) {
            cmd.add("--user=" + docker.getUser());
        }
        cmd.add("--cpus=" + docker.getCpus());
        cmd.add("--memory=" + docker.getMemory());
        cmd.add("--pids-limit=" + docker.getPidsLimit());
        if (docker.isNetworkIsolated()) {
            cmd.add("--network=none");
        }
        cmd.add("--security-opt=no-new-privileges");
        if (docker.getTmpfs() != null && !docker.getTmpfs().isBlank()) {
            cmd.add("--tmpfs");
            cmd.add(docker.getTmpfs());
        }
        cmd.add("-v");
        cmd.add(workspace.toString() + ":/workspace" + (readOnly && docker.isReadOnlyRoot() ? ":ro" : ""));
        cmd.add("--workdir");
        cmd.add("/workspace");
        if (readOnly && docker.isReadOnlyRoot()) {
            cmd.add("--read-only");
        }
        cmd.add(docker.getImage());
        return cmd;
    }

    private ExecutionResult runCommand(List<String> command, String stdin, Duration timeout) throws JudgeExecutionException {
        ProcessBuilder builder = new ProcessBuilder(command);
        builder.redirectErrorStream(false);
        long start = System.nanoTime();
        try {
            Process process = builder.start();

            if (stdin != null && !stdin.isEmpty()) {
                try (OutputStreamWriter writer = new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8)) {
                    writer.write(stdin);
                    writer.flush();
                }
            }

            boolean finished = process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS);
            long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);

            String stdout = "";
            String stderr = "";
            int exitCode = -1;

            if (finished) {
                stdout = readStream(process.getInputStream());
                stderr = readStream(process.getErrorStream());
                exitCode = process.exitValue();
            } else {
                process.destroyForcibly();
            }

            return new ExecutionResult(finished, exitCode, stdout, stderr, durationMs);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new JudgeExecutionException("Docker command interrupted", ex);
        } catch (IOException ex) {
            throw new JudgeExecutionException("Docker command failed", ex);
        }
    }

    private void ensureDockerAvailable() throws JudgeExecutionException {
        try {
            Process process = new ProcessBuilder(docker.getBinary(), "version").start();
            if (!process.waitFor(3, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new JudgeExecutionException("Docker not available (timeout)");
            }
            if (process.exitValue() != 0) {
                throw new JudgeExecutionException("Docker not available: " + readStream(process.getErrorStream()));
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new JudgeExecutionException("Docker check interrupted", ex);
        } catch (IOException ex) {
            throw new JudgeExecutionException("Docker binary not available", ex);
        }
    }

    private String normalize(String text) {
        return text == null ? "" : text.replace("\r", "").trim();
    }

    private String readStream(java.io.InputStream stream) throws IOException {
        return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
    }

    private void cleanup(Path workspace) {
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

    private record ExecutionResult(
            boolean finished, int exitCode, String stdout, String stderr, long durationMs) {}
}
