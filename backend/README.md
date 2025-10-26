# Shodh-a-Code Backend

Spring Boot service delivering contest, problem, submission, and leaderboard APIs for the Shodh-a-Code platform.

## Prerequisites

- Java 17+ (wrapper pins toolchain to 17 until JDK 21 rolls out)
- PostgreSQL 15
- Docker (optional) for running Testcontainers-backed integration tests
- Gradle wrapper (./gradlew) bundled with this module

## Local Development

1. Export database connection variables or update `src/main/resources/application.yml`.
2. Run `./gradlew flywayMigrate` to apply schema migrations to a configured database.
3. Start the service with `./gradlew bootRun`.
4. Execute `./gradlew test` to verify the build (integration tests are skipped automatically when Docker is unavailable).

## Implemented Endpoints

- `GET /api/contests/{contestId}` â€” Returns contest metadata including ordered problems seeded via Flyway (`shodha-2025-sprint` sample data).
- `POST /api/submissions` â€” Accepts contestId/problemId/username/language/sourceCode and returns the persisted submission identifier; the submission is immediately published to the in-process event queue.
- `GET /api/submissions/{submissionId}` â€” Returns the latest submission status, verdict, and execution telemetry populated by the judge worker.
- `GET /api/contests/{contestId}/leaderboard` â€” Computes standings (solved count + penalty) with a 15 second in-memory cache.

Upcoming work will harden the judge with Docker sandboxing, add leaderboard computation, and introduce authentication modules.


## Configuration

Set judge.executor=docker in pplication.yml (or environment) to run submissions inside the Docker image. Default is local, which executes on the host JVM for development.
