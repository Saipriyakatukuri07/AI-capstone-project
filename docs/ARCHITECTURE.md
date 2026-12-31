# Architecture

## Overview
```mermaid
flowchart LR
    Browser["React 18 + TypeScript (Vite)<br/>localhost:5173"] -- "/api proxy" --> API["Spring Boot 3.3 / Java 21<br/>localhost:8080/api/v1"]
    API -- "JPA + Flyway" --> DB[("PostgreSQL 18<br/>db bookworm")]
    Bob["IBM Bob + MCP"] -. "queries" .-> DB
```

## Backend (`backend/`, package `com.bookworm.store`)
Layers: `controller` (HTTP only) -> `service` (business rules, `@Transactional`) -> `repository` (Spring Data JPA).

| Package | Responsibility |
|---------|----------------|
| `controller` | REST endpoints, validation with `@Valid`, `Location` headers; never exposes entities |
| `dto` | Java `record` request and response types |
| `mapper` | Entity to DTO conversion |
| `service` | Pricing, cart, orders, cancellation, payments, gift points, recommendations |
| `repository` | Spring Data JPA repositories and `BookSpecifications` for catalogue filters |
| `entity` | JPA entities for the 17 tables |
| `security` | JWT service and filter, problem+json handlers |
| `config` | Security chain, typed properties (`app.*`, `jwt.*`) |
| `exception` | Domain exceptions and a single `@RestControllerAdvice` returning `ProblemDetail` |

Key services: `PricingService` (subtotal, 12% tax, coupon, points, total), `OrderService` (checkout, stock, delivery date), `OrderCancellationService` (48-hour rule, refunds), `PaymentService` (simulated gateway), `GiftPointService`, `RecommendationService`.

## Database
PostgreSQL 18 owned by Flyway (`V1__init.sql`, `V2__seed.sql`), `spring.jpa.hibernate.ddl-auto=validate`. See [`DATABASE-SCHEMA.md`](DATABASE-SCHEMA.md).

## Frontend (`frontend/src`)
| Folder | Contents |
|--------|----------|
| `pages` | Catalogue, book detail, cart, payment, confirmation, orders, wishlist, writers, login, register |
| `components` | Reusable UI (see [`DESIGN-SYSTEM.md`](DESIGN-SYSTEM.md)) |
| `api` | `client.ts` (fetch wrapper, token, problem+json errors), `endpoints.ts`, `types.ts`, `useFetch.ts` |
| `auth`, `cart` | React contexts for login state and cart count |

React Router handles navigation. Vite proxies `/api` to `localhost:8080`, so no CORS configuration is needed in development.

## Request flow (checkout)
1. `POST /orders` builds an order from the cart (address, optional coupon and gift points); stock is decremented, status `PLACED`.
2. `POST /payments` runs the simulated gateway; success sets the order `PAID` and awards gift points; a card ending `0000` fails with 422.
3. `POST /orders/{id}/cancel` within 48 hours refunds payment and points and restores stock; later returns 409.

## Cross-cutting
- **Contract first:** [`openapi.yaml`](openapi.yaml) is the source of truth; controllers match it.
- **Errors:** RFC 7807 `application/problem+json` with `errors[]` for field errors.
- **Config:** environment variables with local-dev defaults (`DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`).
- **Logging:** SLF4J; no passwords, tokens or card data.

## Decisions
- PostgreSQL over H2/MySQL mentioned in the slides.
- Integration tests use the local `bookworm_test` database, since Docker is not available.
- Payments are simulated; no real gateway.
