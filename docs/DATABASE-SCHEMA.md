# Database schema

PostgreSQL 18, database `bookworm`. The schema is owned by Flyway: [`V1__init.sql`](../backend/src/main/resources/db/migration/V1__init.sql) (17 tables) and [`V2__seed.sql`](../backend/src/main/resources/db/migration/V2__seed.sql) (23 books, 21 categories, 11 authors, 2 coupons). Hibernate runs with `ddl-auto=validate`, so it never changes the schema.

The entity-relationship diagram, column-level tables and assumptions are in [`data-model.md`](data-model.md). This page summarises the conventions and constraints.

## Conventions
- snake_case names; `bigint generated always as identity` primary keys.
- Money is `numeric(12,2)` (Java `BigDecimal`, scale 2); times are `timestamptz`; dates are `date`.
- Prices are snapshotted on `order_items.unit_price` so history survives price changes.

## Tables
| Group | Tables |
|-------|--------|
| Accounts | `users`, `addresses` |
| Catalogue | `books`, `authors`, `publishers`, `categories`, `book_categories` |
| Engagement | `reviews`, `wishlist_items`, `followed_authors` |
| Shopping | `carts`, `cart_items`, `coupons` |
| Orders | `orders`, `order_items`, `payments`, `gift_point_transactions` |

## Constraints worth knowing
| Rule | Where |
|------|-------|
| Unique email | `users.email` |
| Gift point balance never negative | check on `users.gift_points >= 0` |
| Price positive, stock non-negative | checks on `books` |
| One review per user per book; rating 1-5 | unique `(book_id, user_id)`, check on `reviews.rating` |
| One cart per user; one line per book | unique `carts.user_id`, unique `(cart_id, book_id)` |
| Cart quantity positive | check on `cart_items.quantity` |
| One payment per order | unique `payments.order_id` |
| Address used by an order cannot be deleted | `orders.address_id` on delete restrict |
| Cart lines removed with the cart | `cart_items.cart_id` on delete cascade |

## Indexes
`books(author_id)`, `books(lower(title))`, `books(copies_sold desc)`, `books(published_on desc)`, `orders(user_id, created_at desc)`.

## Sensitive data
- `users.password_hash` holds a BCrypt hash.
- `payments` stores only `card_last4`, the name on the card and a simulated transaction reference. The full card number, expiry and CVV are never stored.

## Working with the schema
- Add a new migration `V3__*.sql`; never edit an applied migration.
- Local database and role are created by `scripts/setup-db.ps1`; integration tests use `bookworm_test`, which Flyway wipes on each run.
- Rules such as the 48-hour cancellation, coupon validity and gift point limits live in services, not SQL.
