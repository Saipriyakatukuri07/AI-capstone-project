# Implement Spring Boot API and React UI for the Book Worm e-bookstore

## Summary
Contract-first implementation of the Book Worm store: a Spring Boot 3.3 / Java 21 REST API on PostgreSQL 18 (Flyway) and a React 18 + TypeScript (Vite) frontend that follows the wireframes. The OpenAPI 3.0.3 spec ([`docs/openapi.yaml`](../docs/openapi.yaml), 38 operations) is the source of truth.

## How IBM Bob was used
- **Setup:** `AGENTS.md`, 3 workspace rules, 8 skills and 6 personas in `.bob/`, plus the `bookworm-postgres` MCP server for querying the database.
- **Analysis:** wireframes and capstone slides turned into entities, rules and open questions (`docs/wireframe-analysis.md`).
- **Design:** data model (`docs/data-model.md`, 17 tables, reviewed manually) and the OpenAPI contract.
- **Implementation:** `backend-engineer` generated the layered backend from the spec; `frontend-engineer` built every wireframe screen plus login/register.
- **Verification:** `test-engineer` flow produced unit, MockMvc and integration tests and `docs/api-tests/bookworm.http`; `code-reviewer` found no HIGH issues and its fixes were applied (absolute `Location` headers, cart quantity cap, 409 on editing an address used by an order, PII-free logging, confirmation page fixes).
- The ICA test agent was not available; Bob-generated tests replace it.

## Run
```
powershell scripts/setup-db.ps1      # role + databases bookworm, bookworm_test
powershell scripts/run-backend.ps1   # http://localhost:8080/api/v1 (Swagger UI: /swagger-ui.html)
npm.cmd --prefix frontend install
npm.cmd --prefix frontend run dev    # http://localhost:5173 (proxies /api to :8080)
```
Config comes from env vars with local-dev defaults (`DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`). Change `JWT_SECRET` outside local use.

## Endpoints (base `/api/v1`)
- **Auth/users:** `POST /auth/register`, `POST /auth/login`, `GET|PUT /users/me`
- **Catalogue:** `GET /categories`, `GET /books`, `/books/bestsellers`, `/books/new-launches`, `/books/recommended`, `/books/{id}`, `/books/{id}/related`, `GET /authors/{id}`
- **Reviews:** `GET|POST /books/{id}/reviews`
- **Wishlist/writers:** `GET|POST /wishlist`, `DELETE /wishlist/{bookId}`, `GET|POST /followed-authors`, `DELETE /followed-authors/{authorId}`
- **Cart:** `GET /cart`, `POST /cart/items`, `PATCH|DELETE /cart/items/{bookId}`, `POST|DELETE /cart/coupon`
- **Addresses:** `GET|POST /addresses`, `PUT|DELETE /addresses/{id}`
- **Orders:** `POST|GET /orders`, `GET /orders/buy-again`, `GET /orders/{id}`, `POST /orders/{id}/cancel`
- **Payments/points:** `POST /payments`, `GET /payments/{orderId}`, `GET /gift-points`

Public: register, login, `GET /books/**`, `/categories`, `/authors/**`. Everything else needs a Bearer JWT. Errors are RFC 7807 `application/problem+json`.

## Business rules (all in services, unit tested)
Total = items + 12% tax - coupon - gift points (delivery free). Cancel only within 48h of ordering (409 afterwards); redeemed points are returned and earned points reversed. Delivery date = order date + book delivery days. Gift points: earn 1 per ₹100 paid, redeem ₹1 per point. Coupons `SAVE100`, `BOOK10`. Payments are simulated; a card ending `0000` is declined (422); only the last 4 digits are stored, never CVV.

## Test results
- `mvn -f backend/pom.xml clean verify`: **54 tests, 0 failures**, BUILD SUCCESS.
- `npm.cmd --prefix frontend test`: **28 of 28 passed**; `npm.cmd --prefix frontend run build` succeeds.
- HTTP collection: `docs/api-tests/bookworm.http` (see `docs/api-tests/README.md`).

## Reviewer notes
- No CORS config: the frontend relies on the Vite proxy or same origin.
- JWT is kept in `localStorage`; no XSS sinks were found.
- Cover images are not served by the backend; the UI draws a placeholder.
- Assumptions (tax rate, gift points, coupons) are listed in `docs/data-model.md` and `docs/PLAN.md`.
