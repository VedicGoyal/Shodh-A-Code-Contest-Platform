# End-to-End Tests

E2E coverage will be implemented with Playwright once CI environments are provisioned.

Planned scenarios:

1. Join seeded contest, view problems, submit accepted solution, verify leaderboard update.
2. Submit incorrect code and verify verdict plus stderr rendering.
3. Handle backend outage gracefully with clear error messaging.

To bootstrap later:

```
npm create playwright@latest -- --config tests/e2e/playwright.config.ts
```
