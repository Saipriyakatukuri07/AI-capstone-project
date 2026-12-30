# Book Worm e-Bookstore - Backend (AI Specialist Capstone)

Spring Boot REST backend for an online book store, built with IBM Bob.
Requirements: `docs/wireframe-analysis.md`. Plan: `docs/PLAN.md`. Wireframes: `docs/wireframes/`.

## Stack
- Java 21, Spring Boot 3.3.x, Maven (`mvn`, not the wrapper unless added)
- PostgreSQL 18 (db `bookworm`, user `bookworm`), Flyway migrations
- Frontend: React 18 + TypeScript + Vite, React Router, in `frontend/` (Node 24, npm)
- Spring Web, Spring Data JPA, Spring Security + JWT, Validation, springdoc-openapi
- Tests: JUnit 5, Mockito, MockMvc; integration tests use the local PostgreSQL db `bookworm_test` (wiped by Flyway on each run)
- Windows + PowerShell. Use `;` not `&&` to chain commands.

## Layout
```
backend/                Spring Boot project (package com.bookworm.store)
  src/main/java/...     controller / service / repository / entity / dto / mapper / config / exception
  src/main/resources/   application.properties, db/migration/V*.sql
frontend/               React app (src/pages, components, api, auth) matching docs/wireframes/
docs/                   PLAN.md, wireframe-analysis.md, openapi.yaml, data-model.md, wireframes/
scripts/                PowerShell helpers (see scripts/scripts.md)
.bob/                   rules/, skills/, agents/, settings.json, mcp.json
```

## Workflow (follow in order, one phase per task)
1. Analyze wireframes -> `docs/wireframe-analysis.md` (done) and `docs/data-model.md` (manual review).
2. Contract first: write `docs/openapi.yaml` before any controller code.
3. Generate `backend/` from the spec, then wire PostgreSQL via Flyway.
4. Run `scripts/run-backend.ps1`, exercise every endpoint, then `scripts/test-backend.ps1`.
4b. Build `frontend/` against the running API (`npm run dev`, proxy to :8080), screen by screen from the wireframes.
5. Commit on `feature/api-implementation`, open a PR with `gh`, add the manager as collaborator.

## Commands
- Build/test: `mvn -f backend/pom.xml clean verify`
- Run: `mvn -f backend/pom.xml spring-boot:run`
- API base: http://localhost:8080/api/v1 (servlet context path). Swagger UI: http://localhost:8080/api/v1/swagger-ui.html
- Frontend: `npm --prefix frontend run dev` (http://localhost:5173), build: `npm --prefix frontend run build`

## Rules of engagement
- Specs and data model are the source of truth; change them first, then the code.
- Keep changes minimal and phase-scoped. Do not add features or screens that are not in the wireframes.
- Never commit secrets, `.env`, or real card data. Payments are simulated.
- Prefer the project skills in `.bob/skills/` and personas in `.bob/agents/`:
  `api-architect`, `backend-engineer`, `frontend-engineer`, `test-engineer`, `code-reviewer`, `pr-summarizer`.
- Detailed conventions live in `.bob/rules/`.
