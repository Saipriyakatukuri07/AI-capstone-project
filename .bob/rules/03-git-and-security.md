# Git, security and workflow rules

- Work on branch `feature/api-implementation`. Never commit directly to `main`.
- Small, imperative commits, e.g. `Add OpenAPI spec`, `Implement cart endpoints`, `Add order cancellation rule`.
- Do not commit: `target/`, `.env`, secrets, `install.log`. DB credentials come from env vars with local-dev defaults only.
- Do not run destructive commands (`git reset --hard`, force push, `DROP DATABASE`) without asking.
- One phase at a time (see `docs/PLAN.md`). Mark the phase done only after build + tests pass.
- Before reporting done: run `mvn -f backend/pom.xml clean verify` and exercise the changed endpoints.
- Passwords hashed with BCrypt. JWT secret from `JWT_SECRET`, expiry 60 min.
- Local dev only: DB `bookworm` / user `bookworm` / password `bookworm`, port 5432.
