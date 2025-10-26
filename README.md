# Shodh-a-Code Contest Platform

Mono-repo for the contest MVP described in `shodh_a_code_contest_platform_srs.md`. The repository is public and split into clearly named packages so backend, frontend, and judge concerns stay isolated.

## Repository Layout

- `backend/` - Spring Boot 3 service (Java 17) exposing REST APIs, persisting to PostgreSQL, and publishing judge events.
- `frontend/` - Next.js 14 client (React + TypeScript) that renders the contestant workspace and calls the APIs.
- `judge/` - Docker build context for the Java execution worker used in the MVP.
- `docs/` - Supporting design notes (implementation guide, queue design, etc.).
- `docker-compose.yml` - Local orchestration for PostgreSQL, the backend, and judge worker.

## Local Setup (Docker-first)

1. **Prerequisites**: Docker Desktop 4.27 or newer, Node.js 20, and Git. A local JDK is optional because the backend container ships with Temurin 17.
2. **Clone** the repository and change into it.
3. **Start database, backend, and judge**:
   ```bash
   docker compose up --build
   ```
   - PostgreSQL is available on `localhost:5432` with username `shodh` and password `shodh`.
   - Spring Boot logs `Started ShodhACodeApplication` when the API is ready on `http://localhost:8080`.
4. **Launch the frontend** (outside Docker for fast reloads):
   ```bash
   cd frontend
   npm install        # first run only
   npm run dev        # serves http://localhost:3000
   ```
5. **Access the app** with any username and the seeded contest id:
   - Contest ID: `shodha-2025-sprint`
   - Username: any handle (stored per submission)
6. **Shut down** services when finished:
   ```bash
   docker compose down --volumes
   ```

### Manual commands (optional)

- Backend without Docker: `cd backend && ./gradlew bootRun`
- Backend tests: `cd backend && ./gradlew clean test`
- Frontend production build: `cd frontend && npm run build && npm run start`

## API Design

| Method | Path                                    | Purpose                                                                   |
| ------ | --------------------------------------- | ------------------------------------------------------------------------- |
| GET    | `/api/contests/{contestId}`             | Fetch contest meta-data plus ordered problems and limits.                |
| POST   | `/api/submissions`                      | Accept a submission, persist it, and publish a queue event.              |
| GET    | `/api/submissions/{submissionId}`       | Poll the status, verdict, and execution metrics for a submission.        |
| GET    | `/api/contests/{contestId}/leaderboard` | Return penalty-aware standings for the contest.                          |

### Example: enqueue submission

```http
POST /api/submissions
Content-Type: application/json

{
  "contestId": "shodha-2025-sprint",
  "problemId": "sum-numbers",
  "username": "coder123",
  "language": "java",
  "sourceCode": "public class Main { public static void main(String[] args) { } }"
}
```

Successful response:

```json
{
  "submissionId": "a1f1f6a7-d2e7-42ab-bb04-5d92e856d064",
  "status": "QUEUED",
  "verdict": "UNKNOWN",
  "createdAt": "2025-10-26T08:30:12Z"
}
```

Verdict transitions follow `PENDING -> QUEUED -> RUNNING -> COMPLETED|FAILED`. Final verdicts cover `ACCEPTED`, `WRONG_ANSWER`, `RUNTIME_ERROR`, `TIME_LIMIT_EXCEEDED`, `MEMORY_LIMIT_EXCEEDED`, and `COMPILATION_ERROR` as defined in the SRS.

## Design Choices and Justification

### Backend architecture

- **Modular packages** (`contest`, `problem`, `submission`, `leaderboard`, `judge`) keep domain logic, controllers, and infra concerns separate.
- **In-process queue abstraction** publishes `SubmissionQueuedEvent` via Spring events for the MVP. It keeps latency low, avoids a broker dependency for reviewers, and still lets us swap to RabbitMQ or Kafka by replacing the `SubmissionQueue` bean in Phase III.
- **Flyway migrations** seed schema and reference data on boot, ensuring Docker, local dev, and CI stay in sync.

### Frontend state management

- **Next.js App Router + SWR** handles routing and data fetching with cache revalidation for contests and leaderboards.
- **React hooks** store editor state per problem so contestants can switch problems without losing unsent code.
- **Language selector UX** already renders future languages (Python, C++) while only Java is currently enabled, telegraphing the roadmap without over-promising functionality.

### DevOps, Docker, and judge execution

- **Single `docker-compose.yml`** gives a one-command bootstrapping story that spins up PostgreSQL, the backend, and the judge worker.
- **Judge container** compiles and executes submissions inside Docker to mirror production isolation. The backend supports plugging in additional workers when languages expand.
- **Trade-off**: the frontend runs outside Compose during development to preserve hot reloading. Production will add a dedicated frontend image (tracked in the implementation guide).

## Testing and Quality Gates

- Backend: `./gradlew test` (uses Testcontainers PostgreSQL; skips automatically when Docker is unavailable).
- Frontend: `npm run lint && npm run build`.
- Planned: Playwright smoke tests that exercise full submission flow (documented in `implementation_guide.md`).

## Deployment and GitHub Workflow

1. Build backend artifact: `cd backend && ./gradlew clean bootJar`
2. Build frontend static bundle: `cd frontend && npm run build`
3. Package Docker images (optional): `docker build -t shodh-backend:latest backend/` and `docker build -t shodh-frontend:latest frontend/`
4. Git workflow:
   - `git checkout -b feature/<name>`
   - `git add .`
   - `git commit -m "feat: describe change"`
   - `git push -u origin feature/<name>` and open a pull request targeting `main`

After deployment, hit `http://<host>:8080/actuator/health` and load `http://<host>:3000` to verify the stack before inviting contestants.
