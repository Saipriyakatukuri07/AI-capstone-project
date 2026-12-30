# Design system

The UI follows the wireframes in [`wireframes/`](wireframes/): a dark, IBM Carbon-style theme. All tokens live in [`frontend/src/styles/global.css`](../frontend/src/styles/global.css) as CSS custom properties.

## Colour tokens
| Token | Value | Use |
|-------|-------|-----|
| `--bg` | `#161616` | Page background, navbar |
| `--panel` | `#262626` | Cards, forms, panels |
| `--panel-hover` | `#353535` | Hovered panels and rows |
| `--border` | `#393939` | Dividers and card borders |
| `--field-border` | `#8d8d8d` | Form field bottom border |
| `--text` | `#f4f4f4` | Primary text |
| `--muted` | `#c6c6c6` | Secondary text, inactive nav links |
| `--link` | `#78a9ff` | Links |
| `--primary` / `--primary-hover` | `#0f62fe` / `#0353e9` | Primary buttons (Add to Cart, Pay Now) |
| `--secondary` | `#525252` | Secondary buttons |
| `--danger` | `#da1e28` | Errors, destructive actions (Cancel order) |
| `--success` | `#24a148` | Confirmation, success messages |
| `--star` | `#f1c21b` | Rating stars |

## Typography
- Font stack: IBM Plex Sans, Segoe UI, system-ui, sans-serif.
- Base size 14px, line height 1.4. Headings: h1 24px, h2 22px, h3 20px, all weight 400.

## Layout
- Top navbar, 48px high: logo "Book Worm" | My Orders, My Wishlist, My Writers | search, cart icon with count badge, user icon / login.
- Catalogue: category sidebar and filters on the left, book cards in a grid, pagination below.
- Book detail: cover, details and actions on top; author bio, related reads and reviews below.
- Cart and checkout: items and address form on the left, price summary on the right.

## Components
| Component | File | Notes |
|-----------|------|-------|
| Navbar | `components/Navbar.tsx` | Active link highlight, cart badge |
| BookCard / BookCover | `components/BookCard.tsx`, `BookCover.tsx` | Backend serves no covers, so a generated placeholder is drawn |
| Stars | `components/Stars.tsx` | 1-5 rating display |
| QuantityStepper, AddToCartButton | `components/` | Cart controls |
| AddressForm, PaymentForm | `components/` | Client-side validation mirrors the API |
| GrandTotal | `components/GrandTotal.tsx` | Price, tax, delivery, discount, total |
| Pagination, Breadcrumbs, ErrorMessage | `components/` | Shared UI |

## Interaction and accessibility
- Primary action is one filled blue button per view.
- Errors are shown inline from the API `problem+json` `detail` and `errors[]`.
- Interactive elements are native buttons, links and form controls so keyboard and screen-reader behaviour is standard; cover images carry alt text.
- Currency is formatted as ₹ via `format.ts`.
