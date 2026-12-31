import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { api } from '../api/endpoints'
import type { ReviewRequest } from '../api/types'
import { useFetch } from '../api/useFetch'
import { useAuth } from '../auth/AuthContext'
import { useRequireLogin } from '../auth/useRequireLogin'
import AddToCartButton from '../components/AddToCartButton'
import BookCard from '../components/BookCard'
import BookCover from '../components/BookCover'
import Breadcrumbs from '../components/Breadcrumbs'
import ErrorMessage from '../components/ErrorMessage'
import ReviewForm from '../components/ReviewForm'
import Stars from '../components/Stars'
import { formatDateTime, formatDeliveryDate, formatPrice } from '../format'

const FORMAT_LABELS = { PAPERBACK: 'Paperback', HARDCOVER: 'Hard Cover', EBOOK: 'eBook' }

export default function BookDetailPage() {
  const id = Number(useParams().id)
  const { token } = useAuth()
  const requireLogin = useRequireLogin()
  const [actionError, setActionError] = useState<unknown>(null)
  const [wishlisted, setWishlisted] = useState(false)

  const book = useFetch(() => api.getBook(id), [id])
  const related = useFetch(() => api.listRelated(id), [id])
  const reviews = useFetch(() => api.listReviews(id), [id])
  const followed = useFetch(
    () => (token ? api.listFollowedAuthors() : Promise.resolve([])),
    [token],
  )

  async function addToWishlist() {
    if (!requireLogin()) return
    setActionError(null)
    try {
      await api.addToWishlist(id)
      setWishlisted(true)
    } catch (e) {
      setActionError(e)
    }
  }

  async function toggleFollow(authorId: number, following: boolean) {
    if (!requireLogin()) return
    setActionError(null)
    try {
      if (following) await api.unfollowAuthor(authorId)
      else await api.followAuthor(authorId)
      followed.reload()
    } catch (e) {
      setActionError(e)
    }
  }

  async function submitReview(review: ReviewRequest) {
    if (!requireLogin()) return
    const created = await api.createReview(id, review)
    reviews.setData([created, ...(reviews.data ?? [])])
    book.reload()
  }

  if (book.error) return <ErrorMessage error={book.error} />
  const data = book.data
  if (!data) return <p className="page-message">Loading…</p>

  const following = followed.data?.some((a) => a.id === data.authorId) ?? false
  const categories = data.categories ?? []

  return (
    <div className="detail-page">
      <Breadcrumbs
        items={[
          { label: 'Home', to: '/' },
          ...categories.map((name) => ({ label: name, to: `/?category=${encodeURIComponent(name)}` })),
          { label: data.title },
        ]}
      />
      <div className="detail-layout">
        <div className="detail-main">
          <section className="detail-top">
            <div className="detail-cover">
              <BookCover title={data.title} author={data.authorName} coverImageUrl={data.coverImageUrl} />
            </div>
            <div className="detail-info">
              <h1>{data.title}</h1>
              <p>
                by <Link to={`/?authorId=${data.authorId}`}>{data.authorName}</Link>
              </p>
              {data.description && <p className="muted">{data.description}</p>}
              {data.publisher && <p>Published by: {data.publisher}</p>}
              <p>{FORMAT_LABELS[data.format]}</p>
              {categories.length > 0 && (
                <p>
                  {categories.map((name, i) => (
                    <span key={name}>
                      {i > 0 && ', '}
                      <Link to={`/?category=${encodeURIComponent(name)}`}>{name}</Link>
                    </span>
                  ))}
                </p>
              )}
              <p className="book-card-price large">{formatPrice(data.price)}</p>
              <p className="book-card-delivery">
                Delivery by <strong>{formatDeliveryDate(data.deliveryDate)}</strong>
              </p>
              <div className="detail-actions">
                <AddToCartButton bookId={data.id} />
                <button type="button" className="btn btn-secondary" onClick={addToWishlist}>
                  {wishlisted ? 'Added to Wishlist ✓' : 'Add to Wishlist'}
                </button>
              </div>
              <ErrorMessage error={actionError} />
              <dl className="detail-facts">
                <div>
                  <dt>Language</dt>
                  <dd>
                    <Link to={`/?language=${encodeURIComponent(data.language)}`}>{data.language}</Link>
                  </dd>
                </div>
                <div>
                  <dt>Rating</dt>
                  <dd>
                    <Stars value={data.rating ?? 0} />
                  </dd>
                </div>
                <div>
                  <dt>Sells</dt>
                  <dd>
                    <strong>{data.copiesSold} copies sold</strong>
                  </dd>
                </div>
              </dl>
            </div>
          </section>

          <section className="about-writer">
            <h2>About the writer</h2>
            <div className="writer-row">
              <div className="writer-avatar" aria-hidden="true">
                {data.author.name.charAt(0)}
              </div>
              <div>
                <h3>{data.author.name}</h3>
                <p className="muted">{data.author.bio ?? 'No biography available.'}</p>
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={() => toggleFollow(data.authorId, following)}
                >
                  {following ? 'Unfollow' : 'Follow'}
                </button>
              </div>
            </div>
          </section>

          <section className="reviews">
            <h2>Reviews</h2>
            <div className="reviews-layout">
              <ReviewForm onSubmit={submitReview} />
              <div className="review-list">
                <ErrorMessage error={reviews.error} />
                {reviews.data?.length === 0 && <p className="muted">No reviews yet.</p>}
                {reviews.data?.map((r) => (
                  <article key={r.id} className="review">
                    <h3>{r.reviewer}</h3>
                    <p>{r.comment}</p>
                    <Stars value={r.rating} />
                    <small className="muted"> {formatDateTime(r.createdAt)}</small>
                  </article>
                ))}
              </div>
            </div>
          </section>
        </div>

        <aside className="related-reads">
          <h2>Related Reads</h2>
          <ErrorMessage error={related.error} />
          {related.data?.map((b) => <BookCard key={b.id} book={b} />)}
        </aside>
      </div>
    </div>
  )
}
