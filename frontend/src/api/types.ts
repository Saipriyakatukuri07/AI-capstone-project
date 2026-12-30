// Hand-written from docs/openapi.yaml schemas.

export interface FieldError {
  field?: string
  message?: string
}

export interface Problem {
  type?: string
  title: string
  status: number
  detail?: string
  errors?: FieldError[]
}

export interface RegisterRequest {
  email: string
  password: string
  firstName: string
  lastName: string
  phone?: string
}

export interface LoginRequest {
  email: string
  password: string
}

export interface User {
  id: number
  email: string
  firstName: string
  lastName: string
  phone?: string
  role: 'USER' | 'ADMIN'
  giftPoints: number
  createdAt?: string
}

export interface AuthResponse {
  token: string
  expiresInSeconds: number
  user: User
}

export interface Category {
  id: number
  name: string
  slug: string
}

export interface Author {
  id: number
  name: string
  bio?: string
}

export type BookFormat = 'PAPERBACK' | 'HARDCOVER' | 'EBOOK'

export interface Book {
  id: number
  title: string
  description?: string
  authorId: number
  authorName: string
  format: BookFormat
  language: string
  price: number
  coverImageUrl?: string
  categories?: string[]
  rating?: number
  deliveryDate: string
}

export interface BookDetail extends Book {
  publisher?: string
  stock: number
  copiesSold: number
  publishedOn?: string
  author: Author
}

export interface Page<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface BookSearchParams {
  q?: string
  categoryId?: number
  authorId?: number
  language?: string
  format?: BookFormat
  minPrice?: number
  maxPrice?: number
  page?: number
  size?: number
  sort?: string
}

export interface Review {
  id: number
  bookId: number
  reviewer: string
  rating: number
  comment: string
  createdAt: string
}

export interface ReviewRequest {
  rating: number
  comment: string
}

export interface CartItem {
  book: Book
  quantity: number
  lineTotal: number
}

export interface PriceSummary {
  itemCount: number
  subtotal: number
  tax: number
  deliveryCharge: number
  couponCode?: string | null
  discount: number
  total: number
}

export interface Cart {
  items: CartItem[]
  summary: PriceSummary
}

export interface AddressRequest {
  firstName: string
  lastName: string
  email: string
  addressLine: string
  city: string
  state: string
  pin: string
  country: string
  phoneCountryCode: string
  phoneNumber: string
  isDefault?: boolean
}

export interface Address extends AddressRequest {
  id: number
}

export interface CheckoutRequest {
  addressId: number
  giftPoints?: number
}

export type OrderStatus = 'PLACED' | 'PAID' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED'

export interface OrderItem {
  bookId: number
  title: string
  authorName?: string
  coverImageUrl?: string
  quantity: number
  unitPrice: number
  deliveryDate: string
}

export interface Order {
  id: number
  status: OrderStatus
  items: OrderItem[]
  subtotal: number
  tax: number
  deliveryCharge: number
  couponCode?: string | null
  discount: number
  giftPointsUsed: number
  total: number
  expectedDelivery: string
  createdAt: string
  cancelledAt?: string | null
  cancellable: boolean
  address?: Address
}

export type PaymentMethod = 'CREDIT_CARD' | 'DEBIT_CARD' | 'UPI' | 'WALLET'

export interface PaymentRequest {
  orderId: number
  method: PaymentMethod
  cardNumber?: string
  nameOnCard?: string
  cvv?: string
  expiry?: string
  upiId?: string
}

export interface Payment {
  id: number
  orderId: number
  method: PaymentMethod
  status: 'SUCCESS' | 'FAILED' | 'REFUNDED'
  amount: number
  cardLast4?: string | null
  transactionRef: string
  createdAt: string
}

export interface GiftPoints {
  balance: number
  transactions: {
    id: number
    points: number
    type: 'EARNED' | 'REDEEMED' | 'REFUNDED'
    orderId?: number | null
    createdAt: string
  }[]
}
