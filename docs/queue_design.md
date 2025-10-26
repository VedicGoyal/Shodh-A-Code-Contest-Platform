# Submission Queue Design (MVP)

- **Mechanism**: Spring application events (`ApplicationEventPublisher`) are used as the initial in-process queue.
- **Event Payload**: `SubmissionQueuedEvent` includes `submissionId`, `contestId`, `problemId`, `language`, and `username`.
- **Producer**: `SubmissionService` publishes an event right after persisting a submission.
- **Consumer**: `SubmissionEventListener` delegates to `SubmissionJudgeWorker`, which uses a pluggable executor (local JVM or Docker-based) to compile/run submissions and populate verdicts and metrics.
- **Next Steps**:
  1. Enrich event payloads with execution constraints (time/memory limits) and attach metadata for telemetry.
  2. Harden the executor with Docker-based isolation and real judge tooling once infrastructure permits.
  3. Revisit queue durability requirements before scaling beyond a single backend instance (Spring events remain the default for MVP).




