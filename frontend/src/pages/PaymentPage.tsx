import { useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { api } from '../api/endpoints'
import type { PaymentMethod } from '../api/types'
import { useFetch } from '../api/useFetch'
import ErrorMessage from '../components/ErrorMessage'
import PaymentForm from '../components/PaymentForm'
import type { PaymentDetails } from '../components/PaymentForm'
import { formatPrice } from '../format'

const TABS: { method: PaymentMethod; label: string }[] = [
  { method: 'CREDIT_CARD', label: 'Credit Card' },
  { method: 'DEBIT_CARD', label: 'Debit card' },
  { method: 'UPI', label: 'UPI' },
  { method: 'WALLET', label: 'Wallet' },
]

export default function PaymentPage() {
  const orderId = Number(useParams().orderId)
  const navigate = useNavigate()
  const order = useFetch(() => api.getOrder(orderId), [orderId])
  const [method, setMethod] = useState<PaymentMethod>('CREDIT_CARD')
  const [error, setError] = useState<unknown>(null)
  const [busy, setBusy] = useState(false)

  async function pay(details: PaymentDetails) {
    setBusy(true)
    setError(null)
    try {
      await api.createPayment({ orderId, ...details })
      navigate(`/confirmation/${orderId}`, { replace: true })
    } catch (e) {
      setError(e)
      setBusy(false)
    }
  }

  return (
    <div className="backdrop-page">
      <section className="panel payment-panel" aria-labelledby="payment-heading">
        <header className="payment-header">
          <h1 id="payment-heading">Complete Payment</h1>
          {order.data && <p className="payable">Payable Amount: {formatPrice(order.data.total)}</p>}
        </header>
        <div className="payment-body">
          <div className="payment-tabs" role="tablist" aria-orientation="vertical" aria-label="Payment method">
            {TABS.map((tab) => (
              <button
                key={tab.method}
                type="button"
                role="tab"
                aria-selected={method === tab.method}
                className={method === tab.method ? 'active' : ''}
                onClick={() => {
                  setMethod(tab.method)
                  setError(null)
                }}
              >
                {tab.label}
              </button>
            ))}
          </div>
          <div className="payment-content" role="tabpanel">
            <ErrorMessage error={order.error} />
            <ErrorMessage error={error} />
            <PaymentForm key={method} method={method} busy={busy || !order.data} onSubmit={pay} />
          </div>
        </div>
      </section>
    </div>
  )
}
