# Testing

## Summary
| Suite | Command | Result |
|-------|---------|--------|
| Backend (unit, MockMvc, integration) | `mvn -f backend/pom.xml clean verify` | 54 tests, 0 failures |
| Frontend (Vitest) | `npm --prefix frontend test` | 28 of 28 passed |
| Frontend build | `npm --prefix frontend run build` | Succeeds |
| HTTP collection (manual) | [`api-tests/bookworm.http`](api-tests/bookworm.http) | Full purchase flow |

On Windows PowerShell use `npm.cmd` instead of `npm`.

## Backend
- **Unit tests (JUnit 5, Mockito)** in `src/test/java/com/bookworm/store/service`: `PricingServiceTest`, `OrderServiceTest`, `OrderCancellationServiceTest` (48-hour rule), `PaymentServiceTest`, `GiftPointServiceTest`, `PagingTest`; and `mapper/BookMapperTest`.
- **Integration tests (MockMvc + PostgreSQL)**: `CatalogApiTest` (catalogue, cart cap, stock limit) and `PurchaseFlowTest` (register, cart, coupon, address, checkout, pay, cancel, 409 after 48 hours, address edit conflict).
- **Migration test:** `DatabaseMigrationTest` checks the Flyway schema and seed data.
- Integration tests use the local database `bookworm_test`, which Flyway cleans and migrates on each run. Create it with `scripts/setup-db.ps1`.

## Frontend
Vitest and Testing Library cover the API client, formatting, payment validation, `BookCard`, `Navbar`, `PaymentForm`, `ProtectedRoute` and `ReviewForm`.

## Manual API check
1. Run `scripts/run-backend.ps1` (http://localhost:8080/api/v1).
2. Open `docs/api-tests/bookworm.http` with the VS Code REST Client or import it into Insomnia, then run the requests top to bottom. See [`api-tests/README.md`](api-tests/README.md).

## Scenarios that must keep passing
- Totals: items + 12% tax - coupon - points + delivery.
- Coupon rules: `SAVE100` needs a cart of at least ₹300; `BOOK10` is 10%.
- Cancel within 48 hours succeeds; after 48 hours returns 409; points and stock are restored.
- Card ending `0000` returns 422; only the last 4 digits are stored.
- A cart rejects more than 20 copies of one book (422).
- Protected routes return 401 without a token.

## Limits
The ICA test agent was not available; tests were generated with Bob and reviewed by hand. There is no browser end-to-end suite; UI screens were checked manually and with headless screenshots in `docs/screenshots/`.
