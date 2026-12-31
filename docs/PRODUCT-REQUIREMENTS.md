# Product requirements - Book Worm e-bookstore

Source: capstone slides and wireframes (see [`wireframe-analysis.md`](wireframe-analysis.md), [`wireframes/`](wireframes/)). Currency is INR (₹).

## 1. Goal
An online bookstore where visitors browse and search books, and registered customers buy them with a simulated payment, track and cancel orders, and receive recommendations.

## 2. Users
| Role | Can do |
|------|--------|
| Guest | Browse the catalogue, search, filter, view book and author details |
| Customer (`USER`) | Everything a guest can, plus cart, checkout, payment, orders, wishlist, followed writers, reviews, gift points |

An `ADMIN` role exists in the data model; no admin screens are in scope.

## 3. Functional requirements
| # | Requirement | Screen / endpoint group |
|---|-------------|-------------------------|
| F1 | Register and log in with email + password; log out | Login, Register / Auth |
| F2 | Browse by category; search by title/author; filter by language, format, price range; sort | Catalogue / Catalog |
| F3 | Show Recommended for You, Bestsellers this Month, New Launches | Catalogue / Catalog |
| F4 | Book detail: description, rating, copies sold, author bio, related books, reviews | Book detail / Catalog, Reviews |
| F5 | Review a book: 1-5 stars, text up to 100 characters, one review per user per book | Book detail / Reviews |
| F6 | Wishlist (My Wishlist) and followed authors (My Writers) | Wishlist, Writers |
| F7 | Cart: add, change quantity, remove, apply or remove a coupon | Cart / Cart |
| F8 | Delivery address: enter new or use a saved address | Checkout / Addresses |
| F9 | Checkout showing price, tax, delivery charge, coupon discount, gift points and total | Checkout / Orders |
| F10 | Pay with credit card, debit card, UPI or wallet (simulated) | Payment / Payments |
| F11 | Confirmation with books and tentative delivery dates | Confirmation |
| F12 | My Orders with history, Buy Again, Pay now for unpaid orders | Orders |
| F13 | Cancel an order within 48 hours of placing it | Orders / Orders |
| F14 | Gift points: earn on paid orders, redeem at checkout | Gift points |

## 4. Business rules
- Total = items + tax - coupon discount - gift points redeemed + delivery charge.
- Tax is 12% of the subtotal before discount (`app.tax-rate`). Delivery is free (`app.delivery-charge`).
- Tentative delivery date = order date + the book's delivery days.
- Cancellation is allowed only while `now - order.createdAt <= 48h` and status is `PLACED` or `PAID`; otherwise 409.
- Cancellation returns redeemed points, reverses earned points (capped at the balance) and restores stock.
- Gift points: earn 1 per ₹100 paid; redeem at ₹1 per point; never more than the balance or the payable amount.
- Coupons: `SAVE100` (flat ₹100, minimum cart ₹300) and `BOOK10` (10%).
- A cart holds at most 20 copies of one book.
- Payment is simulated; a card number ending in `0000` is declined (422). Only the last 4 digits are stored; CVV and full number are never stored.
- An address used by an order cannot be edited or deleted (409).

## 5. Non-functional requirements
- Contract-first REST API under `/api/v1`, documented in [`openapi.yaml`](openapi.yaml).
- Java 21, Spring Boot 3.3, PostgreSQL with Flyway migrations, React 18 + TypeScript frontend.
- Stateless JWT authentication (60 minutes), BCrypt password hashing.
- Errors returned as RFC 7807 `application/problem+json`.
- Business rules covered by automated tests (see [`TESTING.md`](TESTING.md)).

## 6. Out of scope
Real payment gateway, admin screens, e-book downloads, email notifications, guest cart persistence, serving cover images from the backend.

## 7. Acceptance
- `mvn -f backend/pom.xml clean verify` passes; `npm --prefix frontend test` and `run build` pass.
- Every wireframe screen works end to end against the running API.
- Pull request open from `feature/api-implementation` with API documentation.
