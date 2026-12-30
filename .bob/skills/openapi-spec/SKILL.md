---
name: openapi-spec
description: Generate or update the OpenAPI 3.0.3 specification (docs/openapi.yaml) for the Book Worm e-bookstore from the wireframe analysis and data model. Use before writing controllers.
---

Inputs: `docs/wireframe-analysis.md`, `docs/data-model.md`, `.bob/rules/02-api-conventions.md`.

Write `docs/openapi.yaml` with these tags and endpoints (base `/api/v1`):
- **Auth**: `POST /auth/register`, `POST /auth/login`, `GET /users/me`, `PUT /users/me`.
- **Catalog**: `GET /categories`, `GET /books` (search `q`, `category`, `author`, `language`, `format`, `minPrice`, `maxPrice`, `sort`, paging), `GET /books/{id}`, `GET /books/{id}/related`, `GET /books/bestsellers`, `GET /books/new-launches`, `GET /books/recommended`, `GET /authors/{id}`.
- **Reviews**: `GET /books/{id}/reviews`, `POST /books/{id}/reviews` (text max 100, rating 1-5).
- **Wishlist / Writers**: `GET|POST /wishlist`, `DELETE /wishlist/{bookId}`, `GET|POST /followed-authors`, `DELETE /followed-authors/{authorId}`.
- **Cart**: `GET /cart`, `POST /cart/items`, `PATCH /cart/items/{bookId}` (quantity), `DELETE /cart/items/{bookId}`, `POST /cart/coupon`, `GET /cart/summary`.
- **Addresses**: `GET|POST /addresses`, `PUT|DELETE /addresses/{id}`.
- **Orders**: `POST /orders` (checkout from cart + addressId + giftPoints), `GET /orders`, `GET /orders/{id}`, `POST /orders/{id}/cancel`, `GET /orders/buy-again`.
- **Payments**: `POST /payments` (methods CREDIT_CARD, DEBIT_CARD, UPI, WALLET), `GET /payments/{orderId}`.
- **Gift points**: `GET /gift-points` (balance + history).

Requirements for the file:
- Reusable `components/schemas`, `securitySchemes.bearerAuth`, shared `Problem` error schema and paging wrapper.
- Examples using the sample data (Joy of Minimalism ₹149, The Path to Success ₹359, coupon discount ₹100, tax ₹62, total ₹470).
- Validate it: `npx --yes @redocly/cli lint docs/openapi.yaml`. Fix all errors before finishing.
