import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import { AuthProvider } from '../auth/AuthContext'
import { CartProvider } from '../cart/CartContext'
import { TOKEN_KEY } from '../api/client'
import Navbar from './Navbar'

function renderNavbar() {
  return render(
    <MemoryRouter>
      <AuthProvider>
        <CartProvider>
          <Navbar />
        </CartProvider>
      </AuthProvider>
    </MemoryRouter>,
  )
}

describe('Navbar', () => {
  const fetchMock = vi.fn<typeof fetch>()

  beforeEach(() => {
    vi.stubGlobal('fetch', fetchMock)
  })
  afterEach(() => {
    fetchMock.mockReset()
    vi.unstubAllGlobals()
  })

  it('shows the logo and the three nav links', () => {
    renderNavbar()
    expect(screen.getByText('Book Worm')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'My Orders' })).toHaveAttribute('href', '/orders')
    expect(screen.getByRole('link', { name: 'My Wishlist' })).toHaveAttribute('href', '/wishlist')
    expect(screen.getByRole('link', { name: 'My Writers' })).toHaveAttribute('href', '/writers')
  })

  it('shows the cart count from GET /cart as a badge when logged in', async () => {
    localStorage.setItem(TOKEN_KEY, 'token')
    fetchMock.mockResolvedValue(
      new Response(
        JSON.stringify({
          items: [],
          summary: { itemCount: 2, subtotal: 508, tax: 62, deliveryCharge: 0, discount: 0, total: 570 },
        }),
        { status: 200, headers: { 'Content-Type': 'application/json' } },
      ),
    )

    renderNavbar()

    expect(await screen.findByTestId('cart-badge')).toHaveTextContent('2')
    expect(fetchMock.mock.calls[0][0]).toBe('/api/v1/cart')
  })

  it('shows no badge and does not call the API when logged out', () => {
    renderNavbar()
    expect(screen.queryByTestId('cart-badge')).not.toBeInTheDocument()
    expect(fetchMock).not.toHaveBeenCalled()
  })
})
