import { Link, NavLink } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'
import { useCart } from '../cart/CartContext'

function LogoIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" aria-hidden="true">
      <rect x="3" y="4" width="18" height="16" rx="1" />
      <path d="M12 4v16M6 9h3M6 13h3M15 9h3M15 13h3" />
    </svg>
  )
}

function CartIcon() {
  return (
    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" aria-hidden="true">
      <path d="M2 3h3l2.5 11h11L21 6H6" />
      <circle cx="9" cy="19" r="1.5" />
      <circle cx="17" cy="19" r="1.5" />
    </svg>
  )
}

function UserIcon() {
  return (
    <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.6" aria-hidden="true">
      <circle cx="12" cy="12" r="10" />
      <circle cx="12" cy="10" r="3.5" />
      <path d="M5.5 18.5c1.5-3 4-4 6.5-4s5 1 6.5 4" />
    </svg>
  )
}

export default function Navbar() {
  const { token, user, logout } = useAuth()
  const { count } = useCart()

  return (
    <header className="navbar">
      <Link to="/" className="navbar-logo">
        <LogoIcon />
        <span>Book Worm</span>
      </Link>
      <nav className="navbar-links" aria-label="Main">
        <NavLink to="/orders">My Orders</NavLink>
        <NavLink to="/wishlist">My Wishlist</NavLink>
        <NavLink to="/writers">My Writers</NavLink>
      </nav>
      <div className="navbar-actions">
        <Link to="/cart" className="navbar-icon" aria-label={`Cart, ${count} items`}>
          <CartIcon />
          {count > 0 && (
            <span className="cart-badge" data-testid="cart-badge">
              {count}
            </span>
          )}
        </Link>
        {token ? (
          <>
            <span className="navbar-icon" title={user ? `${user.firstName} ${user.lastName}` : 'Account'}>
              <UserIcon />
            </span>
            <button type="button" className="link-button" onClick={logout}>
              Log out
            </button>
          </>
        ) : (
          <Link to="/login" className="navbar-icon" aria-label="Log in">
            <UserIcon />
          </Link>
        )}
      </div>
    </header>
  )
}
