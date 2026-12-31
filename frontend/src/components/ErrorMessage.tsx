import { ApiError } from '../api/client'

/** Shows an API problem (detail + field errors) or a generic message. Renders nothing for null. */
export default function ErrorMessage({ error }: { error: unknown }) {
  if (!error) return null
  if (error instanceof ApiError) {
    return (
      <div className="error-message" role="alert">
        <p>{error.detail}</p>
        {error.errors.length > 0 && (
          <ul>
            {error.errors.map((e, i) => (
              <li key={i}>
                {e.field ? `${e.field}: ` : ''}
                {e.message}
              </li>
            ))}
          </ul>
        )}
      </div>
    )
  }
  return (
    <div className="error-message" role="alert">
      <p>Something went wrong. Please try again.</p>
    </div>
  )
}
