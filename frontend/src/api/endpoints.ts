import { request } from './client'
import type {
  Address,
  AddressRequest,
  AuthResponse,
  Author,
  Book,
  BookDetail,
  BookSearchParams,
  Cart,
  Category,
  CheckoutRequest,
  GiftPoints,
  LoginRequest,
  Order,
  Page,
  Payment,
  PaymentRequest,
  RegisterRequest,
  Review,
  ReviewRequest,
} from './types'

// One function per endpoint in docs/openapi.yaml.
export const api = {
  register: (body: RegisterRequest) =>
    request<AuthResponse>('/auth/register', { method: 'POST', body }),
  login: (body: LoginRequest) => request<AuthResponse>('/auth/login', { method: 'POST', body }),

  listCategories: () => request<Category[]>('/categories'),
  searchBooks: (params: BookSearchParams) =>
    request<Page<Book>>('/books', { query: { ...params } }),
  listBestsellers: (limit = 3) => request<Book[]>('/books/bestsellers', { query: { limit } }),
  listNewLaunches: (limit = 3) => request<Book[]>('/books/new-launches', { query: { limit } }),
  listRecommended: (limit = 3) => request<Book[]>('/books/recommended', { query: { limit } }),
  getBook: (id: number) => request<BookDetail>(`/books/${id}`),
  listRelated: (id: number, limit = 4) =>
    request<Book[]>(`/books/${id}/related`, { query: { limit } }),
  getAuthor: (id: number) => request<Author>(`/authors/${id}`),

  listReviews: (bookId: number) => request<Review[]>(`/books/${bookId}/reviews`),
  createReview: (bookId: number, body: ReviewRequest) =>
    request<Review>(`/books/${bookId}/reviews`, { method: 'POST', body }),

  listWishlist: () => request<Book[]>('/wishlist'),
  addToWishlist: (bookId: number) =>
    request<Book>('/wishlist', { method: 'POST', body: { bookId } }),
  removeFromWishlist: (bookId: number) =>
    request<void>(`/wishlist/${bookId}`, { method: 'DELETE' }),

  listFollowedAuthors: () => request<Author[]>('/followed-authors'),
  followAuthor: (authorId: number) =>
    request<Author>('/followed-authors', { method: 'POST', body: { authorId } }),
  unfollowAuthor: (authorId: number) =>
    request<void>(`/followed-authors/${authorId}`, { method: 'DELETE' }),

  getCart: () => request<Cart>('/cart'),
  addCartItem: (bookId: number, quantity = 1) =>
    request<Cart>('/cart/items', { method: 'POST', body: { bookId, quantity } }),
  updateCartItem: (bookId: number, quantity: number) =>
    request<Cart>(`/cart/items/${bookId}`, { method: 'PATCH', body: { quantity } }),
  removeCartItem: (bookId: number) =>
    request<void>(`/cart/items/${bookId}`, { method: 'DELETE' }),
  applyCoupon: (code: string) =>
    request<Cart>('/cart/coupon', { method: 'POST', body: { code } }),
  removeCoupon: () => request<void>('/cart/coupon', { method: 'DELETE' }),

  listAddresses: () => request<Address[]>('/addresses'),
  createAddress: (body: AddressRequest) =>
    request<Address>('/addresses', { method: 'POST', body }),

  checkout: (body: CheckoutRequest) => request<Order>('/orders', { method: 'POST', body }),
  listOrders: (page = 0, size = 5) => request<Page<Order>>('/orders', { query: { page, size } }),
  listBuyAgain: (limit = 6) => request<Book[]>('/orders/buy-again', { query: { limit } }),
  getOrder: (id: number) => request<Order>(`/orders/${id}`),
  cancelOrder: (id: number) => request<Order>(`/orders/${id}/cancel`, { method: 'POST' }),

  createPayment: (body: PaymentRequest) =>
    request<Payment>('/payments', { method: 'POST', body }),

  getGiftPoints: () => request<GiftPoints>('/gift-points'),
}
