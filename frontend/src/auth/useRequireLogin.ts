import { useCallback } from 'react'
import { useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from './AuthContext'

/** Returns a guard: true when logged in, otherwise redirects to /login with a return path and returns false. */
export function useRequireLogin(): () => boolean {
  const { token } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  return useCallback(() => {
    if (token) return true
    navigate('/login', { state: { from: location.pathname + location.search } })
    return false
  }, [token, navigate, location])
}
