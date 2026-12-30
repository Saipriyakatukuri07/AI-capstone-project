import { describe, expect, it } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter, Route, Routes, useLocation } from 'react-router-dom'
import { AuthProvider } from '../auth/AuthContext'
import { TOKEN_KEY } from '../api/client'
import ProtectedRoute from './ProtectedRoute'

function LoginProbe() {
  const location = useLocation()
  const from = (location.state as { from?: string } | null)?.from
  return <p>Login page, return to {from}</p>
}

function renderAt(path: string) {
  return render(
    <MemoryRouter initialEntries={[path]}>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<LoginProbe />} />
          <Route element={<ProtectedRoute />}>
            <Route path="/cart" element={<p>Cart page</p>} />
          </Route>
        </Routes>
      </AuthProvider>
    </MemoryRouter>,
  )
}

describe('ProtectedRoute', () => {
  it('redirects to /login with the return path when there is no token', () => {
    renderAt('/cart')
    expect(screen.getByText('Login page, return to /cart')).toBeInTheDocument()
    expect(screen.queryByText('Cart page')).not.toBeInTheDocument()
  })

  it('renders the protected page when logged in', () => {
    localStorage.setItem(TOKEN_KEY, 'token')
    renderAt('/cart')
    expect(screen.getByText('Cart page')).toBeInTheDocument()
  })
})
