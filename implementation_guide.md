## Implementation Guide: Shodh-a-Code Contest Platform

### 1. Objectives
- Deliver an MVP that supports hosting contests, accepting submissions, judging code inside Docker, and publishing leaderboards.
- Provide a clean architecture that can evolve toward SSO, multi-language judging, and richer analytics.
- Maintain developer ergonomics via containerized tooling, automated tests, and CI-friendly workflows.

### 2. System Overview
- **Backend**: Java 17 (targeting 21), Spring Boot 3, REST APIs, PostgreSQL 15.
- **Frontend**: Next.js 14 with React 18, TypeScript, Tailwind CSS, CodeMirror editor component.
- **Judging Engine**: Docker-based worker that compiles and runs submissions with resource limits.
- **Infrastructure**: Docker Compose for local orchestration; Linux target host; GitHub Actions (or similar) for CI.

### 3. Environment Setup
- Install Java 17 (upgrade to 21 when infrastructure allows), Node.js 20, Docker 24, PostgreSQL 15 client utilities.
- Configure a `.tool-versions` or `.nvmrc` / `.sdkmanrc` if version managers are used.
- Establish `docker-compose.yml` to start PostgreSQL, backend service, and judge worker locally.
- Build the judge Docker image via `docker build -t shodh-a-code-judge:latest judge/` when using Docker-based execution.
- Set up environment variables via `.env` files for database connection strings, JWT secrets (phase II), and Docker registry credentials.

### 4. Data Model Outline
- **Contest**: id, title, description, start/end timestamps, metadata flags.
- **Problem**: id, contest_id, title, statement, time_limit_ms, memory_limit_mb.
- **TestCase**: id, problem_id, stdin, expected_stdout, ordinal, is_sample.
- **Submission**: id, contest_id, problem_id, username, language, status, verdict, created_at, judged_at, score, stderr_log (optional).
- **User** (Phase II): username, display_name, role, auth_provider.

### 5. API Contracts (MVP)
- `GET /api/contests/{contestId}` ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ Contest DTO with problems and metadata.
- `POST /api/submissions` ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ Accepts contestId, problemId, username, language, sourceCode; returns submissionId.
- `GET /api/submissions/{submissionId}` ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ Returns status, verdict, execution stats.
- `GET /api/contests/{contestId}/leaderboard` ÃƒÆ’Ã‚Â¢ÃƒÂ¢Ã¢â€šÂ¬Ã‚Â ÃƒÂ¢Ã¢â€šÂ¬Ã¢â€žÂ¢ Ordered standings with solved count and penalty time.

### 6. Development Phases

#### Phase 0: Project Foundations
- **Goals**: Repository bootstrap, coding standards, CI skeleton, initial documentation.
- **Tasks**: Initialize Git repo structure (`backend/`, `frontend/`, `judge/`, `docs/`); set up linting (Checkstyle, ESLint); configure GitHub Actions (build + test).
- **Deliverables**: Committed boilerplates, contribution guide, verified CI pipeline.
- **Validation**: CI green on empty skeleton builds.

#### Phase 1: Backend Core (Contest & Problem Services)
- **Goals**: Implement REST APIs for contests and problems with PostgreSQL persistence.
- **Tasks**: Scaffold Spring Boot app; configure Flyway migrations for schema; implement repositories/services/controllers for Contest and Problem; seed database with sample data.
- **Deliverables**: `GET /api/contests/{id}` endpoint returning contest and problem data; integration tests covering repository and controller layers.
- **Status**: Completed ÃƒÂ¢Ã¢â€šÂ¬Ã¢â‚¬Â contest domain, Flyway migration, DTOs, controller, and Testcontainers-backed integration test are in place (skips automatically when Docker is unavailable).
- **Validation**: `./gradlew test` passes; Postman/HTTP tests confirm responses.

#### Phase 2: Submission Intake & Queue
- **Goals**: Handle submission creation, persistence, and queue handoff.
- **Tasks**: Add submission entities and migrations; implement `POST /api/submissions`; introduce queue abstraction (Spring application events for MVP); define submission status lifecycle.
- **Deliverables**: Endpoint returns submissionId; submissions stored with status `Pending`; queue worker logs receipt.
- **Status**: In progress ÃƒÂ¢Ã¢â€šÂ¬Ã¢â‚¬Â submission domain, Flyway `V2__submission_schema.sql`, validation layer, queue publisher (Spring events), and integration tests for `POST /api/submissions` completed. Dedicated worker logic remains to move jobs into the judge executor.
- **Validation**: `./gradlew test` exercises submission intake, queue publication, and the local judge executor (integration tests + worker unit tests).

#### Phase 3: Judging Engine Integration
- **Goals**: Execute submissions inside Docker and update verdicts.
- **Tasks**: Build judge worker image (openjdk:21-slim base); script to compile/run Java; mount submission workspace; enforce CPU/memory limits; define gRPC/REST or message protocol between backend and judge worker.
- **Deliverables**: Worker processes queued submissions, updates statuses to `Accepted`/`Wrong Answer` etc.; cleanup of temp files.
- **Validation**: Automated tests with sample submissions; dry-run using Docker Compose.

#### Phase 4: Leaderboard & Polling APIs
- **Goals**: Compute contest standings and expose status endpoints.
- **Tasks**: Implement leaderboard aggregation query/service; use in-memory caching for MVP; ensure submission status polling returns latest verdict and execution metrics.
- **Deliverables**: `GET /api/contests/{id}/leaderboard` returns ordered results; `GET /api/submissions/{id}` reflects final status.
- **Validation**: Integration test verifying ranking rules; performance smoke test with seeded data.

#### Phase 5: Frontend MVP
- **Goals**: Build responsive UI for contest participation.
- **Tasks**: Create Next.js pages for contest join, main dashboard, problem viewer; embed CodeMirror; wire API calls with SWR/polling; handle submission form and status updates; display leaderboard.
- **Deliverables**: Functional frontend served via `npm run dev`; users can submit code and view results.
- **Status**: In progress — contest dashboard, submission flow, and leaderboard consumption are available; editor enhancements and UX polish pending.
- **Validation**: Manual walkthrough for now; add e2e tests (Cypress/Playwright) in a subsequent iteration.

#### Phase 6: DevOps, Observability, and Hardening
- **Goals**: Production readiness.
- **Tasks**: Docker Compose refinement; build multi-stage Dockerfiles; add logging/monitoring (Prometheus/Grafana or ELK optional); document deployment playbook; security audit for Docker isolation; add rate limiting.
- **Deliverables**: Deployment scripts (`docker-compose.prod.yml`, Helm chart optional); runbooks; alerting configuration baseline.
- **Validation**: Staging environment smoke test; load test for 50 submissions/min.

### 7. Coding Practices & Guidelines
- Adopt domain-driven package structure (`contest`, `problem`, `submission`, `leaderboard`, `judge`).
- Use DTO mappers and validation annotations to guard inputs.
- Keep judging scripts language-agnostic via configuration for future multi-language expansion.
- Enforce automated formatting (Spotless, Prettier) and static analysis (SonarLint optional).

### 8. Testing Strategy
- **Unit Tests**: Service and utility layers in backend; React component tests with Vitest.
- **Integration Tests**: Spring Boot test slices using Testcontainers for PostgreSQL.
- **End-to-End**: Simulate complete submission flow using Docker Compose.
- **Performance**: JMeter/Gatling scenarios for submission rate and leaderboard queries.
- **Security**: Basic dependency scanning and container image scanning (Trivy).

### 9. Future Enhancements (Post-MVP)
- SSO integration with Shodh AI portal; JWT-based user sessions.
- Multi-language judging (Python, C++, JavaScript) with language-specific Docker images.
- WebSocket push notifications replacing polling.
- Admin UI for contest/problem authoring.
- Analytics dashboards for contest insights.

### 10. Next Steps
- Harden the local judge executor with Docker-based sandboxing, resource limits, and language extensibility.
- Implement leaderboard aggregation with an in-memory cache for MVP and expose the ranking endpoint.
- Wire the frontend to contest/submission APIs for an interactive participant experience.
- Prepare deployment automation and observability (logging/tracing) ahead of staging rollout.

### 11. Deployment & Repository Workflow
- **Branching & commits**: Create a feature branch (`git checkout -b feature/<name>`), stage scoped changes with `git add`, and commit using Conventional Commit style (`feat(frontend): hero join card`). Run `git status` to confirm a clean tree before pushing.
- **Remote push**: Configure the GitHub remote (`git remote add origin git@github.com:<org>/<repo>.git` if not set) and push via `git push -u origin feature/<name>`. Open a pull request targeting `main`.
- **Backend build**: From `backend/`, run `./gradlew clean bootJar`. The artifact lands in `backend/build/libs/shodh-a-code.jar`. For container delivery, build the image with `docker build -t ghcr.io/<org>/shodh-backend:latest -f backend/Dockerfile .`.
- **Frontend build**: From `frontend/`, run `npm install` (once) followed by `npm run build`. Package a production image with `docker build -t ghcr.io/<org>/shodh-frontend:latest -f frontend/Dockerfile .`.
- **Compose deployment**: Copy `docker-compose.prod.yml` + `.env.prod` to the target host, then run `docker compose --env-file .env.prod -f docker-compose.prod.yml up -d`. This brings up PostgreSQL, backend, frontend, and judge worker with production-ready configs.
- **Database migration**: On deployment, execute `./gradlew flywayMigrate -Penvironment=prod` (or allow the backend container to run Flyway on startup) to keep schema in sync.
- **CI/CD**: GitHub Actions workflow `ci.yml` (to be added) should run backend tests (`./gradlew test`), frontend lint/build (`npm run lint && npm run build`), and optionally publish Docker images on `main` merges.
- **Observability & smoke tests**: After each deploy, hit `/actuator/health` and run the Playwright smoke test suite (`npm run test:e2e`) to ensure web + API correctness before announcing availability.
