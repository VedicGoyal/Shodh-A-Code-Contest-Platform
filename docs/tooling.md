# Tooling Conventions

- **Backend**: Always build and test via the Gradle wrapper (`backend/gradlew`). The custom wrapper downloads Gradle 8.7 into `.gradle-wrapper/` the first time it runs. Do not commit that directory. The toolchain currently targets JDK 17 to accommodate restricted environments; upgrade to JDK 21 once infrastructure support is available. Ensure the installed JDK provides `javac`, which the local judge executor relies on.
- **Frontend**: Use `npm ci` to install dependencies (a `package-lock.json` is checked in). Preferred commands:
  - `npm run lint`
  - `npm test`
  - `npm run build`
- **CI**: GitHub Actions workflow `.github/workflows/ci.yml` mirrors these commands on each push/pull request.
- **Formatting & Linting**: Java formatting to be handled later via Spotless; JavaScript/TypeScript linting uses Next.js defaults via ESLint.
- **Environments**: Align local tool versions with those declared in project configuration to avoid mismatch issues.

- **Judge (Docker)**: Build the judge image with docker build -t shodh-a-code-judge:latest judge/. Enable Docker execution by setting judge.executor=docker in application configuration.\n