import { useState } from 'react'
import type { FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api } from '../api/endpoints'
import type { Address, AddressRequest, Cart } from '../api/types'
import { useFetch } from '../api/useFetch'
import { useCart } from '../cart/CartContext'
import AddressForm, { EMPTY_ADDRESS } from '../components/AddressForm'
import BookCard from '../components/BookCard'
import Breadcrumbs from '../components/Breadcrumbs'
import ErrorMessage from '../components/ErrorMessage'
import GrandTotal from '../components/GrandTotal'
import QuantityStepper from '../components/QuantityStepper'

export default function CartPage() {
  const navigate = useNavigate()
  const { refresh } = useCart()
  const cart = useFetch(() => api.getCart(), [])
  const gift = useFetch(() => api.getGiftPoints(), [])
  const [address, setAddress] = useState<AddressRequest>(EMPTY_ADDRESS)
  const [savedId, setSavedId] = useState<number | null>(null)
  const [giftPoints, setGiftPoints] = useState(0)
  const [itemError, setItemError] = useState<unknown>(null)
  const [payError, setPayError] = useState<unknown>(null)
  const [busy, setBusy] = useState(false)

  /** Runs a cart mutation, updates the cart from its response (or reloads) and refreshes the nav badge. */
  async function change(action: () => Promise<Cart | void>) {
    const result = await action()
    if (result) cart.setData(result)
    else cart.reload()
    await refresh()
  }

  async function changeItem(action: () => Promise<Cart | void>) {
    setItemError(null)
    try {
      await change(action)
    } catch (e) {
      setItemError(e)
    }
  }

  function selectSaved(saved: Address) {
    const { id, ...fields } = saved
    setAddress(fields)
    setSavedId(id)
  }

  function editAddress(value: AddressRequest) {
    setAddress(value)
    setSavedId(null)
  }

  async function handlePay(e: FormEvent) {
    e.preventDefault()
    if (!cart.data) return
    setBusy(true)
    setPayError(null)
    try {
      let addressId = savedId
      if (addressId === null) {
        addressId = (await api.createAddress(address)).id
        setSavedId(addressId)
      }
      const points = Math.min(giftPoints, gift.data?.balance ?? 0, Math.floor(cart.data.summary.total))
      const order = await api.checkout({ addressId, giftPoints: points })
      await refresh()
      navigate(`/payment/${order.id}`)
    } catch (err) {
      setPayError(err)
      setBusy(false)
    }
  }

  const data = cart.data
  return (
    <div className="cart-page">
      <Breadcrumbs items={[{ label: 'Home', to: '/' }, { label: 'Cart' }]} />
      <h1>Shopping Cart</h1>
      <ErrorMessage error={cart.error} />
      {!data && cart.loading && <p className="page-message">Loading…</p>}

      {data && data.items.length === 0 && (
        <p className="panel page-message">
          Your cart is empty. <Link to="/">Continue your Shopping</Link>
        </p>
      )}

      {data && data.items.length > 0 && (
        <>
          <section className="panel cart-items" aria-label="Cart items">
            <ErrorMessage error={itemError} />
            <div className="cart-items-grid">
              {data.items.map((item) => (
                <BookCard key={item.book.id} book={item.book}>
                  <QuantityStepper
                    title={item.book.title}
                    quantity={item.quantity}
                    onChange={(q) => changeItem(() => api.updateCartItem(item.book.id, q))}
                    onRemove={() => changeItem(() => api.removeCartItem(item.book.id))}
                  />
                </BookCard>
              ))}
            </div>
          </section>

          <div className="checkout-row">
            <form id="checkout-form" onSubmit={handlePay}>
              <AddressForm value={address} onChange={editAddress} onSelectSaved={selectSaved} />
              <ErrorMessage error={payError} />
            </form>
            <GrandTotal
              summary={data.summary}
              giftBalance={gift.data?.balance ?? 0}
              giftPoints={Math.min(giftPoints, gift.data?.balance ?? 0, Math.floor(data.summary.total))}
              onGiftPoints={setGiftPoints}
              onApplyCoupon={(code) => change(() => api.applyCoupon(code))}
              onRemoveCoupon={() => change(() => api.removeCoupon())}
              busy={busy}
            />
          </div>
        </>
      )}
    </div>
  )
}
