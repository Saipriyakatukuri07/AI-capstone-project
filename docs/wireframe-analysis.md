# Wireframe analysis (Book Worm e-bookstore)

Source: `AI Specialist - Cloud FullStack - Capstone instructions.pptx.pptx`, slides 3-10.
Images are in [`wireframes/`](wireframes/). Currency is INR (₹).

## Screens -> features

| Slide | Screen | Features the backend must support |
|-------|--------|-----------------------------------|
| 3 | Journey | Login, authentication, category -> brand -> product browsing, basket, address, payment, confirmation, order history + Buy Again, recommendations, related products, gift-point redemption, tentative delivery date, cancel order within 48 hrs |
| 4 | Architecture | Member (guest/registered, login/logout, roles), Store/Catalog, Order, Payment, Shipping modules |
| 6 | Catalogue | Category list, search, filters (language, format, price range), sort, "Recommended for You", "Bestsellers this Month", "New Launches", book cards (cover, title, author, description, format, genres, price, delivery-by date) |
| 7 | Product detail | Book detail, Add to Cart, Add to Wishlist, rating, copies sold, author bio, related reads, reviews (text max 100 chars, 1-5 stars) |
| 8 | Cart + checkout | Cart item quantity +/-, address form (saved address option), price / tax / delivery charge / coupon / discount / total, Pay Now |
| 9 | Payment | Methods: Credit Card, Debit Card, UPI, Wallet; card number, name, CVV, expiry; payable amount |
| 10 | Confirmation | Success message, purchased books with delivery dates, continue shopping |

Top navigation: My Orders, My Wishlist, My Writers (followed authors), cart badge, user icon.

## Data entities

User, Address, Category (genre), Author, Publisher, Book, BookCategory, Review, WishlistItem,
FollowedAuthor, Cart, CartItem, Order, OrderItem, Payment, Coupon, GiftPointTransaction.

## Business rules

- Order total = sum(items) + tax - coupon discount - gift-point redemption + delivery charge (free in the sample).
- Sample numbers: items 508 + tax 62 + free delivery - discount 100 = 470.
- Tentative delivery date = order date + book `deliveryDays` (shown on catalogue, cart and confirmation).
- Cancel allowed only while `now - order.createdAt <= 48h` and status is not DELIVERED / CANCELLED.
- Gift points: earned on paid orders, redeemable at checkout, never more than the payable amount.
- Recommendations: books in categories/authors from the user's order history, excluding already purchased books; fall back to bestsellers.
- Buy Again: items from past orders, still in stock, can be pushed straight into the cart.
- Review text max 100 chars; rating 1-5; one review per user per book.
- Payment is simulated (no real gateway). Never store the CVV; keep only the last 4 digits of a card.
