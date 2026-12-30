import { useState } from 'react'
import type { ChangeEvent, FormEvent } from 'react'
import type { PaymentMethod, PaymentRequest } from '../api/types'
import {
  EMPTY_PAYMENT_FIELDS,
  digitsOnly,
  isCardMethod,
  validatePayment,
} from '../paymentValidation'
import type { PaymentErrors, PaymentFields } from '../paymentValidation'

export type PaymentDetails = Omit<PaymentRequest, 'orderId'>

interface Props {
  method: PaymentMethod
  busy: boolean
  /** Receives the details once; the form clears its own fields right after calling this. */
  onSubmit: (details: PaymentDetails) => void
}

function FieldError({ id, message }: { id: string; message?: string }) {
  return message ? (
    <span id={id} className="field-error" role="alert">
      {message}
    </span>
  ) : null
}

export default function PaymentForm({ method, busy, onSubmit }: Props) {
  const [fields, setFields] = useState<PaymentFields>(EMPTY_PAYMENT_FIELDS)
  const [errors, setErrors] = useState<PaymentErrors>({})

  const set = (key: keyof PaymentFields) => (e: ChangeEvent<HTMLInputElement>) =>
    setFields({ ...fields, [key]: e.target.value })

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    const found = validatePayment(method, fields)
    setErrors(found)
    if (Object.keys(found).length > 0) return

    let details: PaymentDetails = { method }
    if (isCardMethod(method)) {
      details = {
        method,
        cardNumber: digitsOnly(fields.cardNumber),
        nameOnCard: fields.nameOnCard.trim(),
        cvv: fields.cvv,
        expiry: fields.expiry,
      }
    } else if (method === 'UPI') {
      details = { method, upiId: fields.upiId.trim() }
    }
    setFields(EMPTY_PAYMENT_FIELDS) // never keep card data around after submit
    onSubmit(details)
  }

  return (
    <form className="payment-form" onSubmit={handleSubmit} noValidate>
      {isCardMethod(method) && (
        <div className="payment-grid">
          <div className="field">
            <label htmlFor="card-number">Card Number</label>
            <input
              id="card-number"
              inputMode="numeric"
              autoComplete="cc-number"
              placeholder="XXXX-XXXX-XXXX-XXXX"
              aria-invalid={Boolean(errors.cardNumber)}
              aria-describedby="card-number-error"
              value={fields.cardNumber}
              onChange={set('cardNumber')}
            />
            <FieldError id="card-number-error" message={errors.cardNumber} />
          </div>
          <div className="field">
            <label htmlFor="card-name">Name on Card</label>
            <input
              id="card-name"
              autoComplete="cc-name"
              placeholder="Name"
              maxLength={100}
              aria-invalid={Boolean(errors.nameOnCard)}
              aria-describedby="card-name-error"
              value={fields.nameOnCard}
              onChange={set('nameOnCard')}
            />
            <FieldError id="card-name-error" message={errors.nameOnCard} />
          </div>
          <div className="field">
            <label htmlFor="card-cvv">CVV</label>
            <input
              id="card-cvv"
              type="password"
              inputMode="numeric"
              autoComplete="cc-csc"
              maxLength={4}
              placeholder="XXX"
              aria-invalid={Boolean(errors.cvv)}
              aria-describedby="card-cvv-error"
              value={fields.cvv}
              onChange={set('cvv')}
            />
            <FieldError id="card-cvv-error" message={errors.cvv} />
          </div>
          <div className="field">
            <label htmlFor="card-expiry">Date of Expiry</label>
            <input
              id="card-expiry"
              autoComplete="cc-exp"
              placeholder="MM/YYYY"
              maxLength={7}
              aria-invalid={Boolean(errors.expiry)}
              aria-describedby="card-expiry-error"
              value={fields.expiry}
              onChange={set('expiry')}
            />
            <FieldError id="card-expiry-error" message={errors.expiry} />
          </div>
        </div>
      )}

      {method === 'UPI' && (
        <div className="payment-grid">
          <div className="field">
            <label htmlFor="upi-id">UPI id</label>
            <input
              id="upi-id"
              placeholder="name@upi"
              aria-invalid={Boolean(errors.upiId)}
              aria-describedby="upi-id-error"
              value={fields.upiId}
              onChange={set('upiId')}
            />
            <FieldError id="upi-id-error" message={errors.upiId} />
          </div>
        </div>
      )}

      {method === 'WALLET' && <p className="muted">Pay with your wallet balance. Confirm to complete the payment.</p>}

      <div className="payment-actions">
        <button type="submit" className="btn btn-primary" disabled={busy}>
          Pay Now
        </button>
      </div>
    </form>
  )
}

