import { useState } from 'react'
import { api } from '../api/endpoints'
import { useFetch } from '../api/useFetch'
import AddToCartButton from '../components/AddToCartButton'
import BookCard from '../components/BookCard'
import ErrorMessage from '../components/ErrorMessage'

export default function WishlistPage() {
  const wishlist = useFetch(() => api.listWishlist(), [])
  const [removeError, setRemoveError] = useState<unknown>(null)

  async function remove(bookId: number) {
    setRemoveError(null)
    try {
      await api.removeFromWishlist(bookId)
      wishlist.setData((wishlist.data ?? []).filter((b) => b.id !== bookId))
    } catch (e) {
      setRemoveError(e)
    }
  }

  return (
    <div className="list-page">
      <h1>My Wishlist</h1>
      <ErrorMessage error={wishlist.error} />
      <ErrorMessage error={removeError} />
      {wishlist.loading && !wishlist.data && <p>Loading…</p>}
      {wishlist.data?.length === 0 && <p className="muted">Your wishlist is empty.</p>}
      <div className="book-grid">
        {wishlist.data?.map((book) => (
          <BookCard key={book.id} book={book}>
            <div className="card-actions">
              <AddToCartButton bookId={book.id} />
              <button type="button" className="btn btn-secondary" onClick={() => remove(book.id)}>
                Remove
              </button>
            </div>
          </BookCard>
        ))}
      </div>
    </div>
  )
}
