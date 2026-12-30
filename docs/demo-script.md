# Demo script - Book Worm e-Bookstore built with IBM Bob (8-10 min)

## Pre-flight checklist
- [ ] PostgreSQL service `postgresql-x64-18` running; `scripts/setup-db.ps1` already executed (DB `bookworm`).
- [ ] `scripts/run-backend.ps1` starts clean; http://localhost:8080/api/v1/swagger-ui.html opens.
- [ ] Seed data present (23 books, 21 categories, 2 coupons) - check via the `bookworm-postgres` MCP.
- [ ] `npm.cmd --prefix frontend run dev` running at http://localhost:5173.
- [ ] `docs/api-tests/bookworm.http` open (VS Code REST Client) or imported into Insomnia.
- [ ] PR open from `feature/api-implementation`.
- [ ] Terminal font large; no secrets, tokens or `.env` visible.

## Timeline

| Time | Section | What to show |
|------|---------|--------------|
| 0:00-0:30 | Intro | Goal, stack (Spring Boot 3 / Java 21 / PostgreSQL / React). Show `AGENTS.md`, `.bob/rules`, `.bob/skills`, `.bob/agents`, `.bob/mcp.json`. |
| 0:30-1:30 | Wireframes to requirements | `docs/wireframes/`, then `docs/wireframe-analysis.md` (entities, rules, open questions). |
| 1:30-3:00 | OpenAPI contract | Prompt below, then `docs/openapi.yaml` (38 operations) and the Redocly lint result. |
| 3:00-5:00 | Spring Boot generation | Prompt below; walk the package layout (controller / service / repository / dto / mapper). Show `mvn clean verify` = 54 tests green. |
| 5:00-6:00 | PostgreSQL + Flyway + MCP | `V1__init.sql`, `V2__seed.sql`; ask Bob to query tables through `bookworm-postgres`. |
| 6:00-8:30 | Run and exercise | `bookworm.http`: register, login, browse, cart, coupon, address, checkout, pay, cancel. Then the React UI end to end. |
| 8:30-9:30 | Tests | Unit tests (pricing, cancellation 48h, payment), MockMvc/integration tests, frontend `npm test` = 28 passed. Mention ICA agent unavailable, Bob generated the tests. |
| 9:30-10:00 | PR and lessons | PR description, Bob-generated review fixes (Location headers, cart cap, address 409). Lessons: contract first, small phases, verify every output. |

## Prompts used with Bob (show on screen)
1. **Analysis:** "Analyze the wireframes and capstone slides. List entities, features, business rules and open questions." (skill `wireframe-analysis`)
2. **Data model:** "Design the PostgreSQL schema for users, books, cart, orders, payments and gift points." (skill `postgres-data-model`; reviewed manually)
3. **Contract:** "Generate docs/openapi.yaml (OpenAPI 3.0.3) for the Book Worm store from the wireframe analysis and data model." (skill `openapi-spec`)
4. **Backend:** "Scaffold and implement the Spring Boot backend from docs/openapi.yaml and the Flyway schema." (skill `spring-boot-backend`, agent `backend-engineer`)
5. **Frontend:** "Build the React + TypeScript frontend matching the wireframes against /api/v1." (skill `react-frontend`, agent `frontend-engineer`)
6. **Tests:** "Write unit, MockMvc and integration tests plus an HTTP collection for every endpoint." (skill `api-testing`, agent `test-engineer`)
7. **Review:** "Review the backend for correctness, security and conformance to the OpenAPI spec." (agent `code-reviewer`)
8. **PR:** "Write the pull request description including how Bob was used." (agent `pr-summarizer`)

## Business-rule moments to demonstrate
- Total = items + 12% tax - coupon - gift points (+ free delivery).
- Delivery date = order date + book delivery days.
- Cancel within 48h returns 200 and reverses gift points; after 48h returns 409.
- Card ending `0000` is declined (422); only the last 4 digits are stored.
- A cart holds at most 20 copies of one book (422 beyond that).
