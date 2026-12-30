---
name: postgres-data-model
description: Design the PostgreSQL schema and Flyway migrations for the Book Worm store (users, books, cart, orders, payments, gift points). Use when creating or changing tables, entities or seed data.
---

1. Write `docs/data-model.md` with an ER diagram (mermaid) and a table per entity (columns, types, constraints, indexes).
2. Core tables: `users`, `addresses`, `categories`, `authors`, `publishers`, `books`, `book_categories`, `reviews`, `wishlist_items`, `followed_authors`, `carts`, `cart_items`, `orders`, `order_items`, `payments`, `coupons`, `gift_point_transactions`.
3. Rules:
   - snake_case names, `bigint generated always as identity` PKs, `numeric(12,2)` money, `timestamptz` timestamps.
   - FKs with explicit `on delete` behavior; unique `(user_id, book_id)` on reviews and wishlist; check constraints for rating 1-5 and quantity > 0.
   - `orders.status` in (`PLACED`,`PAID`,`SHIPPED`,`DELIVERED`,`CANCELLED`); `orders.created_at` drives the 48h cancel rule.
   - Store price snapshot in `order_items.unit_price` so history survives price changes.
   - Payments keep `card_last4` only.
4. Migrations in `backend/src/main/resources/db/migration`: `V1__init.sql` (schema), `V2__seed.sql` (categories, authors, ~20 books incl. the two from the wireframes, coupons such as `SAVE100`, a demo user).
5. Verify by running the app against PostgreSQL and querying via the `bookworm-postgres` MCP server or `psql`.
