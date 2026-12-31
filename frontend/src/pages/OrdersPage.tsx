import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/endpoints'
import type { Order } from '../api/types'
import { useFetch } from '../api/useFetch'
import AddToCartButton from '../components/AddToCartButton'
import BookCard from '../components/BookCard'
import BookCover from '../components/BookCover'
import ErrorMessage from '../components/ErrorMessage'
import Pagination from '../components/Pagination'
import { formatDateTime, formatDeliveryDate, formatPrice } from '../format'

function OrderCard({ order, onCancel }: { order: Order; onCancel: (id: number) => void }) {
  return (
    <article className="panel order-card">
      <header className="order-header">
        <h3>Order #{order.id}</h3>
        <span className={`status status-${order.status.toLowerCase()}`}>{order.status}</span>
        <span className="muted">Placed {formatDateTime(order.createdAt)}</span>
      </header>
      <ul className="order-items">
        {order.items.map((item) => (
          <li key={item.bookId} className="order-item">
            <div className="order-item-cover">
              <BookCover title={item.title} author={item.authorName} coverImageUrl={item.coverImageUrl} />
            </div>
            <div>
              <strong>{item.title}</strong>
              {item.authorName && <div className="muted">by {item.authorName}</div>}
              <div>
                {item.quantity} × {formatPrice(item.unitPrice)}
              </div>
              <div className="book-card-delivery">
                Delivery by <strong>{formatDeliveryDate(item.deliveryDate)}</strong>
              </div>
            </div>
          </li>
        ))}
      </ul>
      <dl className="totals order-totals">
        <div>
          <dt>Price</dt>
          <dd>{formatPrice(order.subtotal, true)}</dd>
        </div>
        <div>
          <dt>Tax</dt>
          <dd>{formatPrice(order.tax, true)}</dd>
        </div>
        <div>
          <dt>Delivery Charges</dt>
          <dd>{order.deliveryCharge === 0 ? 'Free' : formatPrice(order.deliveryCharge, true)}</dd>
        </div>
        {order.discount > 0 && (
          <div>
            <dt>Discount{order.couponCode ? ` (${order.couponCode})` : ''}</dt>
            <dd>{formatPrice(order.discount, true)}</dd>
          </div>
        )}
        {order.giftPointsUsed > 0 && (
          <div>
            <dt>Gift points used</dt>
            <dd>{order.giftPointsUsed}</dd>
          </div>
        )}
        <div className="total-amount">
          <dt>Total Amount</dt>
          <dd>{formatPrice(order.total, true)}</dd>
        </div>
      </dl>
      {order.status === 'PLACED' && (
        <Link to={`/payment/${order.id}`} className="btn btn-primary">
          Pay now
        </Link>
      )}
      {order.cancellable && (
        <button type="button" className="btn btn-danger" onClick={() => onCancel(order.id)}>
          Cancel order
        </button>
      )}
    </article>
  )
}

export default function OrdersPage() {
  const [page, setPage] = useState(0)
  const [cancelError, setCancelError] = useState<unknown>(null)
  const orders = useFetch(() => api.listOrders(page), [page])
  const buyAgain = useFetch(() => api.listBuyAgain(), [])

  async function cancel(id: number) {
    setCancelError(null)
    try {
      const updated = await api.cancelOrder(id)
      if (orders.data) {
        orders.setData({
          ...orders.data,
          content: orders.data.content.map((o) => (o.id === id ? updated : o)),
        })
      }
    } catch (e) {
      setCancelError(e)
    }
  }

  return (
    <div className="list-page">
      <h1>My Orders</h1>
      <ErrorMessage error={orders.error} />
      <ErrorMessage error={cancelError} />
      {orders.loading && !orders.data && <p>Loading…</p>}
      {orders.data?.content.length === 0 && <p className="muted">You have not placed any orders yet.</p>}
      {orders.data?.content.map((order) => <OrderCard key={order.id} order={order} onCancel={cancel} />)}
      <Pagination page={page} totalPages={orders.data?.totalPages ?? 0} onChange={setPage} />

      <section className="book-section">
        <h2>Buy again</h2>
        <ErrorMessage error={buyAgain.error} />
        {buyAgain.data?.length === 0 && <p className="muted">Nothing to buy again yet.</p>}
        <div className="book-grid">
          {buyAgain.data?.map((book) => (
            <BookCard key={book.id} book={book}>
              <AddToCartButton bookId={book.id} />
            </BookCard>
          ))}
        </div>
      </section>
    </div>
  )
}
