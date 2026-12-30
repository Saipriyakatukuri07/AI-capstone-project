import { Link, useParams } from 'react-router-dom'
import { api } from '../api/endpoints'
import { useFetch } from '../api/useFetch'
import BookCover from '../components/BookCover'
import ErrorMessage from '../components/ErrorMessage'
import { formatDeliveryDate, formatPrice } from '../format'

const PAID_STATUSES = ['PAID', 'SHIPPED', 'DELIVERED']

export default function ConfirmationPage() {
  const orderId = Number(useParams().orderId)
  const order = useFetch(() => api.getOrder(orderId), [orderId])
  const status = order.data?.status
  const paid = status !== undefined && PAID_STATUSES.includes(status)

  return (
    <div className="backdrop-page">
      <section className="panel confirmation-panel">
        {paid && <div className="success-check" aria-hidden="true">&#10003;</div>}
        {paid && <h1>Your purchase of the following reads is successful</h1>}
        {status && !paid && (
          <h1>
            Order #{orderId} is {status.toLowerCase()}
            {status === 'PLACED' && (
              <>
                {' '}
                <Link to={`/payment/${orderId}`}>Pay now</Link>
              </>
            )}
          </h1>
        )}
        <ErrorMessage error={order.error} />
        <div className="confirmation-items">
          {order.data?.items.map((item) => (
            <article key={item.bookId} className="book-card">
              <Link to={`/books/${item.bookId}`} className="book-card-cover">
                <BookCover title={item.title} author={item.authorName} coverImageUrl={item.coverImageUrl} />
              </Link>
              <div className="book-card-body">
                <h3 className="book-card-title">
                  <Link to={`/books/${item.bookId}`}>{item.title}</Link>
                </h3>
                {item.authorName && <p className="book-card-author">by {item.authorName}</p>}
                <p className="book-card-format">Quantity: {item.quantity}</p>
                <p className="book-card-price">{formatPrice(item.unitPrice)}</p>
                <p className="book-card-delivery">
                  Delivery by <strong>{formatDeliveryDate(item.deliveryDate)}</strong>
                </p>
              </div>
            </article>
          ))}
        </div>
        <Link to="/" className="btn btn-primary">
          Continue your Shopping
        </Link>
      </section>
    </div>
  )
}
