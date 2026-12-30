# REST API conventions

- Contract-first: `docs/openapi.yaml` (OpenAPI 3.0.3) is the source of truth. Controllers must match it exactly.
- Base path `/api/v1`. Plural nouns, kebab-case: `/books`, `/cart/items`, `/orders/{id}/cancel`.
- Methods: GET read, POST create/action, PUT replace, PATCH partial, DELETE remove.
- Status codes: 200, 201 (+`Location`), 204, 400 validation, 401, 403, 404, 409 rule conflict (e.g. cancel after 48h), 422 business validation.
- Pagination: `page` (0-based), `size` (default 12, max 50), `sort=field,dir`. Response wrapper `{content, page, size, totalElements, totalPages}`.
- Public endpoints: `POST /auth/register`, `POST /auth/login`, `GET /books/**`, `GET /categories`, `GET /authors/**`. Everything else needs a Bearer JWT.
- Every operation has `operationId`, tags, summary, request/response schemas and example payloads.
- Error body is `application/problem+json` with `type`, `title`, `status`, `detail`, `errors[]` for field errors.
- Card data: accept `cardNumber`, `cvv`, `expiry` only on `POST /payments`; persist masked last-4 only; never return them.
