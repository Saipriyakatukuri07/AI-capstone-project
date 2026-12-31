interface Props {
  value: number
  /** When given, the stars become a 1-5 input. */
  onChange?: (rating: number) => void
}

export default function Stars({ value, onChange }: Props) {
  const stars = [1, 2, 3, 4, 5]
  if (onChange) {
    return (
      <div className="stars stars-input" role="group" aria-label="Your rating">
        {stars.map((n) => (
          <button
            key={n}
            type="button"
            className="star-button"
            aria-label={`${n} star${n > 1 ? 's' : ''}`}
            aria-pressed={n <= value}
            onClick={() => onChange(n)}
          >
            {n <= value ? '★' : '☆'}
          </button>
        ))}
      </div>
    )
  }
  const rounded = Math.round(value)
  return (
    <span className="stars" role="img" aria-label={`Rating ${value.toFixed(1)} out of 5`}>
      {stars.map((n) => (n <= rounded ? '★' : '☆')).join('')}
    </span>
  )
}
