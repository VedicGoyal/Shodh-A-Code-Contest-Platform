# Shodh-a-Code Judge Worker

Docker image responsible for compiling and executing untrusted contest submissions in an isolated environment.

## Capabilities

- Compiles Java submissions with JDK 21 (future work: additional languages).
- Enforces resource limits via Docker runtime flags (`--cpus`, `--memory`).
- Entry commands are invoked from the backend; the image simply provides tooling (bash, javac/java).

## Usage

```bash
docker build -t shodh-a-code-judge:latest judge/
```

The backend`s Docker-based executor will run the image with a bind-mounted workspace containing the submission source.

## Notes

- Keep the image lean; the backend applies runtime CPU/memory limits per execution.
- If Docker is not available, the backend falls back to the local in-process executor.
