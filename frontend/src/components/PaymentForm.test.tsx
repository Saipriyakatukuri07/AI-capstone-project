import { describe, expect, it, vi } from 'vitest'
import { fireEvent, render, screen } from '@testing-library/react'
import { validatePayment, EMPTY_PAYMENT_FIELDS } from '../paymentValidation'
import PaymentForm from './PaymentForm'

function fillCard(values: { number?: string; name?: string; cvv?: string; expiry?: string }) {
  fireEvent.change(screen.getByLabelText('Card Number'), { target: { value: values.number ?? '' } })
  fireEvent.change(screen.getByLabelText('Name on Card'), { target: { value: values.name ?? '' } })
  fireEvent.change(screen.getByLabelText('CVV'), { target: { value: values.cvv ?? '' } })
  fireEvent.change(screen.getByLabelText('Date of Expiry'), { target: { value: values.expiry ?? '' } })
}

describe('PaymentForm validation', () => {
  it('shows an error for every invalid card field and does not submit', () => {
    const onSubmit = vi.fn()
    render(<PaymentForm method="CREDIT_CARD" busy={false} onSubmit={onSubmit} />)

    fireEvent.click(screen.getByRole('button', { name: 'Pay Now' }))

    expect(screen.getByText('Enter a card number of 13 to 19 digits')).toBeInTheDocument()
    expect(screen.getByText('Enter the name on the card')).toBeInTheDocument()
    expect(screen.getByText('Enter a 3 or 4 digit CVV')).toBeInTheDocument()
    expect(screen.getByText('Use the format MM/YYYY')).toBeInTheDocument()
    expect(onSubmit).not.toHaveBeenCalled()
  })

  it('rejects a bad expiry format and an expired card', () => {
    const onSubmit = vi.fn()
    render(<PaymentForm method="DEBIT_CARD" busy={false} onSubmit={onSubmit} />)

    fillCard({ number: '4111111111111111', name: 'Asha Rao', cvv: '123', expiry: '13/2030' })
    fireEvent.click(screen.getByRole('button', { name: 'Pay Now' }))
    expect(screen.getByText('Use the format MM/YYYY')).toBeInTheDocument()

    fillCard({ number: '4111111111111111', name: 'Asha Rao', cvv: '123', expiry: '01/2020' })
    fireEvent.click(screen.getByRole('button', { name: 'Pay Now' }))
    expect(screen.getByText('This card has expired')).toBeInTheDocument()
    expect(onSubmit).not.toHaveBeenCalled()
  })

  it('submits clean card details once and clears the fields afterwards', () => {
    const onSubmit = vi.fn()
    render(<PaymentForm method="CREDIT_CARD" busy={false} onSubmit={onSubmit} />)

    fillCard({ number: '4111-1111 1111 1111', name: ' Asha Rao ', cvv: '123', expiry: '12/2099' })
    fireEvent.click(screen.getByRole('button', { name: 'Pay Now' }))

    expect(onSubmit).toHaveBeenCalledOnce()
    expect(onSubmit).toHaveBeenCalledWith({
      method: 'CREDIT_CARD',
      cardNumber: '4111111111111111',
      nameOnCard: 'Asha Rao',
      cvv: '123',
      expiry: '12/2099',
    })
    expect(screen.getByLabelText('Card Number')).toHaveValue('')
    expect(screen.getByLabelText('CVV')).toHaveValue('')
  })

  it('validates the UPI id and submits it', () => {
    const onSubmit = vi.fn()
    render(<PaymentForm method="UPI" busy={false} onSubmit={onSubmit} />)

    fireEvent.change(screen.getByLabelText('UPI id'), { target: { value: 'not-an-upi' } })
    fireEvent.click(screen.getByRole('button', { name: 'Pay Now' }))
    expect(screen.getByText('Enter a valid UPI id, e.g. name@upi')).toBeInTheDocument()

    fireEvent.change(screen.getByLabelText('UPI id'), { target: { value: 'asha@upi' } })
    fireEvent.click(screen.getByRole('button', { name: 'Pay Now' }))
    expect(onSubmit).toHaveBeenCalledWith({ method: 'UPI', upiId: 'asha@upi' })
  })

  it('submits the wallet method without any fields', () => {
    const onSubmit = vi.fn()
    render(<PaymentForm method="WALLET" busy={false} onSubmit={onSubmit} />)
    fireEvent.click(screen.getByRole('button', { name: 'Pay Now' }))
    expect(onSubmit).toHaveBeenCalledWith({ method: 'WALLET' })
  })
})

describe('validatePayment', () => {
  it('accepts a valid card and the current month as expiry', () => {
    const now = new Date(2026, 6, 15)
    const fields = { ...EMPTY_PAYMENT_FIELDS, cardNumber: '4111111111111111', nameOnCard: 'A', cvv: '1234', expiry: '07/2026' }
    expect(validatePayment('CREDIT_CARD', fields, now)).toEqual({})
    expect(validatePayment('CREDIT_CARD', { ...fields, expiry: '06/2026' }, now).expiry).toBe('This card has expired')
  })
})
