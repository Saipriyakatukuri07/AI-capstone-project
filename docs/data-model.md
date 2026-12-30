# Data model (PostgreSQL)

Derived from [`wireframe-analysis.md`](wireframe-analysis.md). Schema is owned by Flyway (`V1__init.sql`, `V2__seed.sql`).
Conventions: snake_case, `bigint generated always as identity` PKs, money `numeric(12,2)`, times `timestamptz`.

## ER diagram

```mermaid
erDiagram
    USERS ||--o{ ADDRESSES : has
    USERS ||--o| CARTS : owns
    USERS ||--o{ ORDERS : places
    USERS ||--o{ REVIEWS : writes
    USERS ||--o{ WISHLIST_ITEMS : saves
    USERS ||--o{ FOLLOWED_AUTHORS : follows
    USERS ||--o{ GIFT_POINT_TRANSACTIONS : earns
    AUTHORS ||--o{ BOOKS : writes
    AUTHORS ||--o{ FOLLOWED_AUTHORS : followed
    PUBLISHERS ||--o{ BOOKS : publishes
    BOOKS }o--o{ CATEGORIES : tagged
    BOOKS ||--o{ REVIEWS : receives
    BOOKS ||--o{ WISHLIST_ITEMS : in
    BOOKS ||--o{ CART_ITEMS : in
    BOOKS ||--o{ ORDER_ITEMS : sold_as
    CARTS ||--o{ CART_ITEMS : contains
    COUPONS ||--o{ CARTS : applied_to
    ADDRESSES ||--o{ ORDERS : ships_to
    ORDERS ||--|{ ORDER_ITEMS : contains
    ORDERS ||--o| PAYMENTS : paid_by
    ORDERS ||--o{ GIFT_POINT_TRANSACTIONS : affects
```

## Tables

### users
| Column | Type | Notes |
|--------|------|-------|
| id | bigint PK | |
| email | varchar(150) | unique, not null |
| password_hash | varchar(100) | BCrypt |
| first_name, last_name | varchar(60) | not null |
| phone | varchar(20) | |
| role | varchar(10) | `USER` \| `ADMIN`, default `USER` |
| gift_points | integer | balance, default 0, check >= 0 |
| created_at | timestamptz | default now() |

### addresses
| Column | Type | Notes |
|--------|------|-------|
| id | bigint PK | |
| user_id | bigint FK users | on delete cascade |
| first_name, last_name | varchar(60) | wireframe slide 8 |
| email | varchar(150) | |
| address_line | varchar(200) | |
| city, state, country | varchar(80) | country default `India` |
| pin | varchar(10) | |
| phone_country_code | varchar(5) | default `+91` |
| phone_number | varchar(15) | |
| is_default | boolean | "Use Saved Address" |

An address referenced by an order cannot be deleted (409).

### categories / authors / publishers
- `categories(id, name unique, slug unique)`: genre list on the catalogue sidebar.
- `authors(id, name, bio)`: "About the writer".
- `publishers(id, name unique)`.

### books
| Column | Type | Notes |
|--------|------|-------|
| id | bigint PK | |
| title | varchar(200) | |
| description | varchar(1000) | |
| author_id | bigint FK authors | |
| publisher_id | bigint FK publishers | |
| format | varchar(15) | `PAPERBACK` \| `HARDCOVER` \| `EBOOK` |
| language | varchar(30) | |
| price | numeric(12,2) | check > 0 |
| stock | integer | check >= 0 |
| delivery_days | integer | tentative delivery = order date + this |
| copies_sold | integer | "Sells: N copies sold", bestsellers |
| published_on | date | "New Launches" |
| cover_image_url | varchar(300) | |

Indexes: `author_id`, `lower(title)`, `copies_sold desc`, `published_on desc`.
Average rating is computed from `reviews`.

### book_categories
`(book_id FK, category_id FK)` PK on both; genre tags such as Non-fiction / Self Help.

### reviews
`id, book_id FK, user_id FK, rating smallint check 1..5, comment varchar(100), created_at`, unique `(book_id, user_id)`.

### wishlist_items / followed_authors
- `wishlist_items(user_id, book_id, added_at)` PK `(user_id, book_id)`. Nav "My Wishlist".
- `followed_authors(user_id, author_id, followed_at)` PK `(user_id, author_id)`. Nav "My Writers".

### carts / cart_items
- `carts(id, user_id unique FK, coupon_code FK coupons.code null, updated_at)`: one active cart per user.
- `cart_items(id, cart_id FK on delete cascade, book_id FK, quantity integer check > 0)`, unique `(cart_id, book_id)`.

### coupons
`id, code unique, discount_type (FLAT|PERCENT), discount_value numeric(12,2), min_order_amount numeric(12,2) default 0, active boolean, expires_on date null`.

### orders
| Column | Type | Notes |
|--------|------|-------|
| id | bigint PK | |
| user_id | bigint FK users | |
| address_id | bigint FK addresses | on delete restrict |
| status | varchar(12) | `PLACED` \| `PAID` \| `SHIPPED` \| `DELIVERED` \| `CANCELLED` |
| subtotal, tax, delivery_charge | numeric(12,2) | slide 8 "Price", "Tax", "Delivery Charges" |
| coupon_code | varchar(30) | snapshot |
| discount | numeric(12,2) | coupon discount |
| gift_points_used | integer | 1 point = ₹1 |
| total | numeric(12,2) | subtotal + tax + delivery - discount - points |
| expected_delivery | date | latest item delivery date |
| created_at | timestamptz | drives the 48 hour cancel rule |
| cancelled_at | timestamptz | null unless cancelled |

Indexes: `(user_id, created_at desc)`.

### order_items
`id, order_id FK cascade, book_id FK, quantity, unit_price numeric(12,2), delivery_date date`. Price is a snapshot so history survives price changes. Feeds order history, "Buy Again" and recommendations.

### payments
| Column | Type | Notes |
|--------|------|-------|
| id | bigint PK | |
| order_id | bigint FK, unique | one payment per order |
| method | varchar(12) | `CREDIT_CARD` \| `DEBIT_CARD` \| `UPI` \| `WALLET` |
| status | varchar(10) | `SUCCESS` \| `FAILED` \| `REFUNDED` |
| amount | numeric(12,2) | |
| card_last4 | char(4) | only last 4 digits; CVV and full number are never stored |
| name_on_card | varchar(100) | |
| transaction_ref | varchar(40) | simulated gateway id |
| created_at | timestamptz | |

### gift_point_transactions
`id, user_id FK, order_id FK null, points integer (non-zero), type (EARNED|REDEEMED|REFUNDED), created_at`. `users.gift_points` is the running balance.

## Business rules enforced in services (not in SQL)
- Order total as above; coupon must be active, unexpired and meet `min_order_amount`.
- Gift points redeemed <= user balance and <= amount payable after coupon.
- Cancel allowed only if `now - created_at <= 48h` and status in (`PLACED`, `PAID`); refund payment and points, restore stock.
- Checkout decrements stock, empties the cart, awards points on successful payment.
- Recommendations: books sharing categories/authors with the user's ordered books, excluding owned; fallback to bestsellers.

## Assumptions (not in the wireframes, change if you disagree)
- Earn 1 gift point per ₹100 paid; redeem at ₹1 per point.
- Tax rate 12% (config `app.tax-rate`); the wireframe's ₹62 on ₹508 is illustrative (12% would be ₹60.96).
- Delivery charge is free (0.00), configurable.
- One cart per user; no guest cart persistence (guests can only browse).
