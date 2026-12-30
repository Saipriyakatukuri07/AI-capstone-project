import { useState } from 'react'
import type { FormEvent } from 'react'
import type { PriceSummary } from '../api/types'
import { formatPrice } from '../format'
import ErrorMessage from './ErrorMessage'

interface Props {
  summary: PriceSummary
  giftBalance: number
  giftPoints: number
  onGiftPoints: (points: number) => void
  onApplyCoupon: (code: string) => Promise<void>
  onRemoveCoupon: () => Promise<void>
  busy: boolean
}

export default function GrandTotal({
  summary,
  giftBalance,
  giftPoints,
  onGiftPoints,
  onApplyCoupon,
  onRemoveCoupon,
  busy,
}: Props) {
  const [code, setCode] = useState('')
  const [couponError, setCouponError] = useState<unknown>(null)

  async function runCoupon(action: () => Promise<void>) {
    setCouponError(null)
    try {
      await action()
      setCode('')
    } catch (e) {
      setCouponError(e)
    }
  }

  function handleApply(e: FormEvent) {
    e.preventDefault()
    if (code.trim()) void runCoupon(() => onApplyCoupon(code.trim()))
  }

  const payable = Math.max(0, summary.total - giftPoints)

  return (
    <section className="panel grand-total" aria-labelledby="grand-total-heading">
      <div className="grand-total-art" aria-hidden="true" />
      <div className="grand-total-body">
        <h2 id="grand-total-heading">Grand Total</h2>
        <dl className="totals">
          <div>
            <dt>Price ({summary.itemCount} items)</dt>
            <dd>{formatPrice(summary.subtotal, true)}</dd>
          </div>
          <div>
            <dt>Tax</dt>
            <dd>{formatPrice(summary.tax, true)}</dd>
          </div>
          <div>
            <dt>Delivery Charges</dt>
            <dd>{summary.deliveryCharge === 0 ? 'Free' : formatPrice(summary.deliveryCharge, true)}</dd>
          </div>
        </dl>

        {summary.couponCode ? (
          <p className="coupon-applied">
            Coupon <strong>{summary.couponCode}</strong> applied{' '}
            <button type="button" className="link-button" onClick={() => runCoupon(onRemoveCoupon)}>
              Remove
            </button>
          </p>
        ) : (
          <form className="coupon-form" onSubmit={handleApply}>
            <input
              aria-label="Coupon code"
              placeholder="Apply Coupon"
              maxLength={30}
              value={code}
              onChange={(e) => setCode(e.target.value)}
            />
            <button type="submit" className="btn btn-primary">
              Apply
            </button>
          </form>
        )}
        <ErrorMessage error={couponError} />

        <dl className="totals">
          <div>
            <dt>Discount</dt>
            <dd>{formatPrice(summary.discount)}</dd>
          </div>
          <div className="gift-points">
            <dt>
              <label htmlFor="gift-points">Gift points (balance {giftBalance})</label>
            </dt>
            <dd>
              <input
                id="gift-points"
                type="number"
                min={0}
                max={Math.min(giftBalance, Math.floor(summary.total))}
                value={giftPoints}
                onChange={(e) => onGiftPoints(Math.max(0, Math.floor(Number(e.target.value)) || 0))}
              />
            </dd>
          </div>
          <div className="total-amount">
            <dt>Total Amount</dt>
            <dd>{formatPrice(payable)}</dd>
          </div>
        </dl>

        <button type="submit" form="checkout-form" className="btn btn-primary pay-now" disabled={busy}>
          Pay Now
        </button>
      </div>
    </section>
  )
}
