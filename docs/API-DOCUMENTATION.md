# API documentation

The full contract is [`openapi.yaml`](openapi.yaml) (OpenAPI 3.0.3, 38 operations). It is the source of truth; controllers match it.

- Base URL: `http://localhost:8080/api/v1`
- Swagger UI (running app): `http://localhost:8080/api/v1/swagger-ui.html`
- Manual requests: [`api-tests/bookworm.http`](api-tests/bookworm.http)

## Authentication
Public: `POST /auth/register`, `POST /auth/login`, `GET /categories`, `GET /books/**` (except `/books/recommended`), `GET /authors/**`. Everything else needs `Authorization: Bearer <JWT>`. Tokens expire after 60 minutes.

```http
POST /api/v1/auth/login
Content-Type: application/json

{ "email": "reader@example.com", "password": "..." }
```
The response contains the token to send on later requests.

## Conventions
- Plural nouns, kebab-case paths; JSON bodies.
- Pagination: `page` (0-based), `size` (default 12, max 50), `sort=field,dir`. Responses are `{content, page, size, totalElements, totalPages}`.
- Status codes: 200, 201 (with `Location`), 204, 400 validation, 401, 403, 404, 409 rule conflict, 422 business validation.
- Errors are `application/problem+json` with `type`, `title`, `status`, `detail` and `errors[]` for field errors.

## Endpoints
| Group | Operations |
|-------|------------|
| Auth / users | `POST /auth/register`, `POST /auth/login`, `GET /users/me`, `PUT /users/me` |
| Catalogue | `GET /categories`, `GET /books`, `GET /books/bestsellers`, `GET /books/new-launches`, `GET /books/recommended`, `GET /books/{id}`, `GET /books/{id}/related`, `GET /authors/{id}` |
| Reviews | `GET /books/{id}/reviews`, `POST /books/{id}/reviews` |
| Wishlist / writers | `GET /wishlist`, `POST /wishlist`, `DELETE /wishlist/{bookId}`, `GET /followed-authors`, `POST /followed-authors`, `DELETE /followed-authors/{authorId}` |
| Cart | `GET /cart`, `POST /cart/items`, `PATCH /cart/items/{bookId}`, `DELETE /cart/items/{bookId}`, `POST /cart/coupon`, `DELETE /cart/coupon` |
| Addresses | `GET /addresses`, `POST /addresses`, `PUT /addresses/{id}`, `DELETE /addresses/{id}` |
| Orders | `POST /orders`, `GET /orders`, `GET /orders/buy-again`, `GET /orders/{id}`, `POST /orders/{id}/cancel` |
| Payments / points | `POST /payments`, `GET /payments/{orderId}`, `GET /gift-points` |

## Behaviour to note
| Case | Result |
|------|--------|
| Register with an existing email | 409 |
| Protected route without a token | 401 |
| Cart quantity above 20 for one book | 422 |
| Coupon inactive, expired or below its minimum | 422 |
| Cancel an order older than 48 hours | 409 |
| Edit or delete an address used by an order | 409 |
| Pay with a card number ending `0000` | 422 (declined) |

## Payments
`POST /payments` is the only endpoint that accepts `cardNumber`, `cvv` and `expiry`. Only the last 4 digits are stored, and none of these fields is ever returned.

## Money
All amounts are INR with two decimals: `subtotal`, `tax`, `deliveryCharge`, `discount`, `giftPointsUsed` (₹1 per point) and `total`.
