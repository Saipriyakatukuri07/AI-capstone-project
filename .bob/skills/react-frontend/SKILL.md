---
name: react-frontend
description: Build the Book Worm React + TypeScript (Vite) frontend that matches the wireframes and calls the /api/v1 backend. Use when creating or changing anything under frontend/.
---

1. Scaffold: `npm create vite@latest frontend -- --template react-ts`, then add `react-router-dom`. Vite dev proxy `/api` -> `http://localhost:8080`. Scripts: `dev`, `build`, `test` (Vitest + Testing Library).
2. Layout from `docs/wireframes/`: dark theme, top nav (Book Worm logo, My Orders, My Wishlist, My Writers, cart icon with count badge, user icon), breadcrumb row on detail/cart pages.
3. Pages (one per wireframe screen):
   - Catalogue (slide 6): category sidebar, search, filters (language, format, price range), sort, sections Recommended / Bestsellers / New Launches, book cards with "Delivery by <date>".
   - Product detail (slide 7): details, Add to Cart, Add to Wishlist, author bio, related reads, reviews (max 100 chars, 1-5 stars).
   - Cart + checkout (slide 8): items with quantity stepper, address form with "Use Saved Address", Grand Total (price, tax, delivery, coupon, discount, total), Pay Now.
   - Payment (slide 9): tabs Credit Card / Debit Card / UPI / Wallet, card fields, Pay Now.
   - Confirmation (slide 10): success message, purchased books with delivery dates, Continue your Shopping.
   - My Orders (history, Buy Again, Cancel within 48h), My Wishlist, My Writers. Plus Login/Register.
4. Code layout: `src/api` (typed fetch client from `docs/openapi.yaml`), `src/auth` (token context), `src/components`, `src/pages`, `src/styles`. No UI framework beyond plain CSS modules unless asked; no state library, use React state/context.
5. Never store or log card data in the client beyond submitting it once to `POST /payments`. Show backend `ProblemDetail` errors inline.
6. Verify with `npm --prefix frontend run build` and `npm --prefix frontend test`, then check each screen in a browser against the running backend.
