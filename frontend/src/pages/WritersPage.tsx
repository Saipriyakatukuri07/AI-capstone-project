import { useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api/endpoints'
import { useFetch } from '../api/useFetch'
import ErrorMessage from '../components/ErrorMessage'

export default function WritersPage() {
  const writers = useFetch(() => api.listFollowedAuthors(), [])
  const [error, setError] = useState<unknown>(null)

  async function unfollow(authorId: number) {
    setError(null)
    try {
      await api.unfollowAuthor(authorId)
      writers.setData((writers.data ?? []).filter((a) => a.id !== authorId))
    } catch (e) {
      setError(e)
    }
  }

  return (
    <div className="list-page">
      <h1>My Writers</h1>
      <ErrorMessage error={writers.error} />
      <ErrorMessage error={error} />
      {writers.loading && !writers.data && <p>Loading…</p>}
      {writers.data?.length === 0 && <p className="muted">You are not following any writers yet.</p>}
      <ul className="writer-list">
        {writers.data?.map((author) => (
          <li key={author.id} className="panel writer-row">
            <div className="writer-avatar" aria-hidden="true">
              {author.name.charAt(0)}
            </div>
            <div>
              <h3>{author.name}</h3>
              {author.bio && <p className="muted">{author.bio}</p>}
              <Link to={`/?authorId=${author.id}`}>View books</Link>{' '}
              <button type="button" className="btn btn-secondary" onClick={() => unfollow(author.id)}>
                Unfollow
              </button>
            </div>
          </li>
        ))}
      </ul>
    </div>
  )
}
