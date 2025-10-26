# Shodh-a-Code Frontend

Next.js 14 application that delivers the contest participant experience for the Shodh-a-Code platform.

## Prerequisites

- Node.js 20
- npm (or pnpm/yarn if preferred)

## Commands

- `npm run dev` — Start development server on `http://localhost:3000`.
- `npm run build` — Create production build.
- `npm run start` — Serve the production build.
- `npm run lint` — Run ESLint.
- `npm test` — Execute Vitest test suite.

## Configuration

Set environment variables in `.env.local`:

- `NEXT_PUBLIC_API_BASE_URL` (optional) — Defaults to `http://localhost:8080`. Point to the backend origin if different.

## Current Features

- Lobby page to join a contest using an ID and username (use seeded sample `shodha-2025-sprint`).
- Contest dashboard showing problems, Java code editor, submission form, and stdout/stderr feedback.
- Submission polling for verdicts plus live leaderboard consumption from the backend.

Future iterations will integrate richer editors, authentication, and push-based updates.
