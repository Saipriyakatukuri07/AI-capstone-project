import { useState } from 'react'
import type { FormEvent } from 'react'
import type { ReviewRequest } from '../api/types'
import ErrorMessage from './ErrorMessage'
import Stars from './Stars'

export const MAX_COMMENT_LENGTH = 100

interface Props {
  onSubmit: (review: ReviewRequest) => Promise<void>
}

export default function ReviewForm({ onSubmit }: Props) {
  const [comment, setComment] = useState('')
  const [rating, setRating] = useState(0)
  const [error, setError] = useState<unknown>(null)
  const [busy, setBusy] = useState(false)

  async function handleSubmit(e: FormEvent) {
    e.preventDefault()
    setBusy(true)
    setError(null)
    try {
      await onSubmit({ rating, comment: comment.trim() })
      setComment('')
      setRating(0)
    } catch (err) {
      setError(err)
    } finally {
      setBusy(false)
    }
  }

  return (
    <form className="review-form" onSubmit={handleSubmit}>
      <div className="review-form-label">
        <label htmlFor="review-comment">Leave Your Review</label>
        <span aria-live="polite">
          {comment.length}/{MAX_COMMENT_LENGTH}
        </span>
      </div>
      <textarea
        id="review-comment"
        placeholder="Placeholder text"
        maxLength={MAX_COMMENT_LENGTH}
        value={comment}
        onChange={(e) => setComment(e.target.value.slice(0, MAX_COMMENT_LENGTH))}
      />
      <ErrorMessage error={error} />
      <div className="review-form-footer">
        <Stars value={rating} onChange={setRating} />
        <button
          type="submit"
          className="btn btn-primary"
          disabled={busy || rating === 0 || comment.trim() === ''}
        >
          Submit →
        </button>
      </div>
    </form>
  )
}
