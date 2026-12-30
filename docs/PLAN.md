# Book Worm e-Bookstore - Implementation Plan

Goal: working Spring Boot + PostgreSQL backend and a React frontend matching the wireframes, built with IBM Bob, delivered as a GitHub PR plus a demo video.
Requirements: [`wireframe-analysis.md`](wireframe-analysis.md). Wireframes: [`wireframes/`](wireframes/).

## Status

| # | Phase | Output | Owner (Bob persona / skill) | Status |
|---|-------|--------|------------------------------|--------|
| 0 | Environment + Bob setup | `AGENTS.md`, `.bob/*`, `scripts/*`, tools installed, PostgreSQL 18 + `bookworm` DB | - | Done |
| 1 | Wireframe analysis | `docs/wireframe-analysis.md` | `wireframe-analysis` | Done |
| 2 | Data model | `docs/data-model.md` | `api-architect` / `postgres-data-model` | Done (assumptions listed in the doc) |
| 3 | OpenAPI spec | `docs/openapi.yaml` (38 operations, lints clean with Redocly) | `api-architect` / `openapi-spec` | Done |
| 4 | Backend scaffold + Flyway schema + seed | `backend/`, `V1__init.sql` (17 tables), `V2__seed.sql` (23 books, 21 categories, 2 coupons); `mvn clean verify` green, app boots on PostgreSQL | `backend-engineer` / `spring-boot-backend` | Done |
| 5 | Auth + catalog + reviews/wishlist | endpoints + unit tests | `backend-engineer` | Done |
| 6 | Cart + addresses + coupon | endpoints + unit tests | `backend-engineer` | Done |
| 7 | Orders, payments (simulated), gift points, 48h cancel, delivery date | endpoints + unit tests | `backend-engineer` | Done |
| 8 | Recommendations + buy-again + related books | endpoints + tests | `backend-engineer` | Done |
| 9 | React frontend scaffold (Vite + React + TypeScript, router, API client, auth) | `frontend/` builds | `frontend-engineer` / `react-frontend` | Done |
| 10 | Frontend screens: catalogue, product detail, cart + checkout, payment, confirmation, My Orders, My Wishlist, My Writers | all wireframe screens working against the API | `frontend-engineer` / `react-frontend` | Done |
| 11 | Tests + HTTP collection | `docs/api-tests/`, passing `mvn verify`, `npm test` | `test-engineer` / `api-testing` | Done (54 backend tests, 28 frontend tests) |
| 12 | Review | findings fixed | `code-reviewer` | Done |
| 13 | Git, PR, manager access | PR on personal GitHub | `pr-summarizer` / `git-pr-workflow` | Prepared - needs `gh auth login` |
| 14 | Demo video | `docs/demo-script.md` + recording | `demo-recording` | Script written - recording is manual |

Rule: finish a backend phase only after `mvn -f backend/pom.xml clean verify` passes and changed endpoints are exercised; a frontend phase only after `npm run build` passes and the screens are checked in the browser.

## Environment

| Item | State |
|------|-------|
| Java 21, Maven 3.9, Git, Node 24 | Installed |
| GitHub CLI 2.108, Insomnia 13.5 | Installed via winget (open a new terminal; run `gh auth login`) |
| PostgreSQL 18.7 | Installed as service `postgresql-x64-18`, port 5432; DB/role `bookworm` created by `scripts/setup-db.ps1` |
| Bob config | `AGENTS.md`, `.bob/settings.json`, `.bob/mcp.json`, 3 rules, 8 skills, 6 agents |
| MCP | `bookworm-postgres` (query DB from Bob) - works once PostgreSQL has the `bookworm` DB |
| ICA test agent | Not available here. Fallback: Bob-generated tests + HTTP collection |
| Cloud deploy (ROKS/ROSA) | Optional; local deployment only unless cluster access exists |

## Phase details

**2. Data model.** Tables: users, addresses, categories, authors, publishers, books, book_categories, reviews, wishlist_items, followed_authors, carts, cart_items, orders, order_items, payments, coupons, gift_point_transactions. You review it manually (requirement says data model is a manual step).

**3. OpenAPI.** Endpoint groups: Auth, Catalog, Reviews, Wishlist/Writers, Cart, Addresses, Orders, Payments, Gift points (see `.bob/skills/openapi-spec/SKILL.md`). Lint with Redocly.

**4. Scaffold.** Maven project, Spring Boot 3.3.x, Java 21, Flyway, springdoc, JWT security. App boots against PostgreSQL with `ddl-auto=validate`.

**7. Key rules.** Total = items + tax - coupon - gift points + delivery. Cancel only within 48h of order creation (409 afterwards). Delivery date = order date + book delivery days. Payment simulated; store only last 4 card digits, never CVV.

**9-10. Frontend.** React 18 + TypeScript + Vite in `frontend/`, React Router, dark theme and layout copied from the wireframes (top nav: Book Worm, My Orders, My Wishlist, My Writers, cart badge, user icon). Calls `/api/v1` through a Vite dev proxy to `localhost:8080`; JWT kept in memory + `localStorage`. Screens map 1:1 to wireframe slides 6-10 (see `wireframe-analysis.md`).

## Decisions and assumptions (confirm if different)
1. Backend and a React frontend (as requested); the UI follows the wireframes only, no extra screens beyond login/register and the nav pages (My Orders, My Wishlist, My Writers).
2. PostgreSQL 18 (slides 11 vs 12 mention MySQL/H2; PostgreSQL wins). Tests run against the local `bookworm_test` database (no Docker on this machine, so no Testcontainers); Flyway cleans and re-migrates it on each test run.
3. Auth = email + password, BCrypt, JWT bearer (60 min). Guest = unauthenticated browsing.
4. Payments are simulated and always succeed unless the card number ends with `0000` (to test failure).
5. Currency INR, tax 12% (`app.tax-rate`) rounded to 2 decimals; the wireframe's ₹62 on ₹508 is illustrative.
6. Coupons: seed `SAVE100` (flat ₹100, min cart ₹300) and `BOOK10` (10%).

## Known dev defaults and notes
- JWT secret has a dev-only default in application.properties; set `JWT_SECRET` for anything beyond local use.
- No CORS config: the frontend uses the Vite proxy (`/api` -> :8080) or the same origin.
- Token is stored in `localStorage`; no XSS sinks were found in review.
- Orders in PLACED status show a *Pay now* link on My Orders (pay later via `POST /payments`).
- Backend does not serve cover images; the frontend draws a placeholder cover.

## Risks
- PostgreSQL install blocked by corporate policy -> use Testcontainers/H2 for tests, ask SME for DB option.
- ICA agent unavailable -> document Bob-generated tests as the AI test generator.
- Bob MCP server needs a restart after `.bob/mcp.json` changes.

## Definition of done
- `mvn -f backend/pom.xml clean verify` green; app starts; Swagger UI lists every endpoint in `docs/openapi.yaml`.
- Every endpoint exercised in Insomnia/HTTP file; data visible in PostgreSQL.
- PR open from `feature/api-implementation` with API docs; manager added as collaborator.
- Demo video recorded following `docs/demo-script.md`.
