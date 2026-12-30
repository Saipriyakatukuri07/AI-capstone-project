import { useState } from 'react'
import type { ChangeEvent, FormEvent } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import ErrorMessage from '../components/ErrorMessage'
import { useAuth } from '../auth/AuthContext'

export default function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const from = (location.state as { from?: string } | null)?.from ?? '/'
  const [form, setForm] = useState({ email: '', password: '', firstName: '', lastName: '', phone: '' })
  const [error, setError] = useState<unknown>(null)
  const [busy, setBusy] = useState(false)

  const set = (key: keyof typeof form) => (e: ChangeEvent<HTMLInputElement>) =>
    setForm({ ...form, [key]: e.target.value })

  async function handleSubmit(e: FormEvent) {
    e.preventDefault()
    setBusy(true)
    setError(null)
    try {
      await register({ ...form, phone: form.phone || undefined })
      navigate(from, { replace: true })
    } catch (err) {
      setError(err)
      setBusy(false)
    }
  }

  return (
    <section className="auth-page">
      <form className="panel auth-form" onSubmit={handleSubmit}>
        <h1>Create account</h1>
        <ErrorMessage error={error} />
        <label className="field">
          <span>First name</span>
          <input required maxLength={60} autoComplete="given-name" value={form.firstName} onChange={set('firstName')} />
        </label>
        <label className="field">
          <span>Last name</span>
          <input required maxLength={60} autoComplete="family-name" value={form.lastName} onChange={set('lastName')} />
        </label>
        <label className="field">
          <span>E-mail</span>
          <input type="email" required maxLength={150} autoComplete="email" value={form.email} onChange={set('email')} />
        </label>
        <label className="field">
          <span>Password (min 8 characters)</span>
          <input
            type="password"
            required
            minLength={8}
            maxLength={72}
            autoComplete="new-password"
            value={form.password}
            onChange={set('password')}
          />
        </label>
        <label className="field">
          <span>Phone (optional)</span>
          <input type="tel" maxLength={20} autoComplete="tel" value={form.phone} onChange={set('phone')} />
        </label>
        <button type="submit" className="btn btn-primary" disabled={busy}>
          Register
        </button>
        <p>
          Already registered? <Link to="/login" state={{ from }}>Log in</Link>
        </p>
      </form>
    </section>
  )
}

