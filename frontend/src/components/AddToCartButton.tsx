import { useState } from 'react'
import { useRequireLogin } from '../auth/useRequireLogin'
import { useCart } from '../cart/CartContext'
import ErrorMessage from './ErrorMessage'

export default function AddToCartButton({ bookId }: { bookId: number }) {
  const { addItem } = useCart()
  const requireLogin = useRequireLogin()
  const [added, setAdded] = useState(false)
  const [error, setError] = useState<unknown>(null)

  async function handleClick() {
    if (!requireLogin()) return
    setError(null)
    try {
      await addItem(bookId)
      setAdded(true)
    } catch (e) {
      setError(e)
    }
  }

  return (
    <>
      <button type="button" className="btn btn-primary" onClick={handleClick}>
        {added ? 'Added to Cart ✓' : 'Add to Cart'}
      </button>
      <ErrorMessage error={error} />
    </>
  )
}
