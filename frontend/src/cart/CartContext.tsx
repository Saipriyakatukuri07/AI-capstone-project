import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import type { ReactNode } from 'react'
import { api } from '../api/endpoints'
import { useAuth } from '../auth/AuthContext'

interface CartContextValue {
  /** Total quantity of items, shown in the nav badge. */
  count: number
  refresh: () => Promise<void>
  addItem: (bookId: number, quantity?: number) => Promise<void>
}

const CartContext = createContext<CartContextValue | null>(null)

export function CartProvider({ children }: { children: ReactNode }) {
  const { token } = useAuth()
  const [count, setCount] = useState(0)

  const refresh = useCallback(async () => {
    if (!token) {
      setCount(0)
      return
    }
    try {
      setCount((await api.getCart()).summary.itemCount)
    } catch {
      setCount(0)
    }
  }, [token])

  useEffect(() => {
    void refresh()
  }, [refresh])

  const addItem = useCallback(async (bookId: number, quantity = 1) => {
    const cart = await api.addCartItem(bookId, quantity)
    setCount(cart.summary.itemCount)
  }, [])

  const value = useMemo(() => ({ count, refresh, addItem }), [count, refresh, addItem])
  return <CartContext.Provider value={value}>{children}</CartContext.Provider>
}

export function useCart(): CartContextValue {
  const ctx = useContext(CartContext)
  if (!ctx) throw new Error('useCart must be used inside CartProvider')
  return ctx
}
