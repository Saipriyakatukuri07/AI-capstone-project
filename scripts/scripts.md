# scripts

PowerShell helpers. Run from the repo root, e.g. `powershell -ExecutionPolicy Bypass -File scripts\setup-db.ps1`.

| Script | Purpose |
|--------|---------|
| `setup-db.ps1` | Creates role `bookworm` / password `bookworm` and database `bookworm` in the local PostgreSQL. Params: `-SuperPassword` (postgres user password, default `postgres`), `-Port` (default 5432). Idempotent. |
| `run-backend.ps1` | `mvn clean install -DskipTests` then `spring-boot:run` for `backend/`. |
| `test-backend.ps1` | `mvn clean verify` (all tests) and prints the surefire summary. Exit code = Maven's. |
| `git-checkin.ps1` | `git init`, branch `feature/api-implementation`, add, commit, push if `origin` exists. |

## Prerequisites (this machine)
- Java 21, Maven 3.9, Git, Node 24: installed.
- GitHub CLI (`gh`) and Insomnia: installed via winget. Run `gh auth login` once.
- PostgreSQL 18.7: installed as a Windows service (port 5432, `postgres` password `postgres`); `setup-db.ps1` created the `bookworm` DB.
- Optional: restart Bob after changing `.bob/mcp.json` so the `bookworm-postgres` MCP server connects.

## Environment variables (all optional, defaults are for local dev)
`DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`.
