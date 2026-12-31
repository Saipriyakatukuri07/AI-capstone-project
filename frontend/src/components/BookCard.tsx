import type { ReactNode } from 'react'
import { Link } from 'react-router-dom'
import type { Book } from '../api/types'
import { formatDeliveryDate, formatPrice } from '../format'
import BookCover from './BookCover'

const FORMAT_LABELS: Record<Book['format'], string> = {
  PAPERBACK: 'Paperback',
  HARDCOVER: 'Hard Cover',
  EBOOK: 'eBook',
}

interface Props {
  book: Book
  /** Extra controls under the card (quantity stepper, remove, add to cart...). */
  children?: ReactNode
}

export default function BookCard({ book, children }: Props) {
  return (
    <article className="book-card">
      <Link to={`/books/${book.id}`} className="book-card-cover">
        <BookCover title={book.title} author={book.authorName} coverImageUrl={book.coverImageUrl} />
      </Link>
      <div className="book-card-body">
        <h3 className="book-card-title">
          <Link to={`/books/${book.id}`}>{book.title}</Link>
        </h3>
        <p className="book-card-author">
          by <Link to={`/?authorId=${book.authorId}`}>{book.authorName}</Link>
        </p>
        {book.description && <p className="book-card-description">{book.description}</p>}
        <p className="book-card-format">{FORMAT_LABELS[book.format]}</p>
        {book.categories && book.categories.length > 0 && (
          <p className="book-card-tags">
            {book.categories.map((name, i) => (
              <span key={name}>
                {i > 0 && ', '}
                <Link to={`/?category=${encodeURIComponent(name)}`}>{name}</Link>
              </span>
            ))}
          </p>
        )}
        <p className="book-card-price">{formatPrice(book.price)}</p>
        <p className="book-card-delivery">
          Delivery by <strong>{formatDeliveryDate(book.deliveryDate)}</strong>
        </p>
        {children}
      </div>
    </article>
  )
}

