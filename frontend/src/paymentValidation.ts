import type { PaymentMethod } from './api/types'

export interface PaymentFields {
  cardNumber: string
  nameOnCard: string
  cvv: string
  expiry: string
  upiId: string
}

export type PaymentErrors = Partial<Record<keyof PaymentFields, string>>

export const EMPTY_PAYMENT_FIELDS: PaymentFields = {
  cardNumber: '',
  nameOnCard: '',
  cvv: '',
  expiry: '',
  upiId: '',
}

export function isCardMethod(method: PaymentMethod): boolean {
  return method === 'CREDIT_CARD' || method === 'DEBIT_CARD'
}

export function digitsOnly(cardNumber: string): string {
  return cardNumber.replace(/[\s-]/g, '')
}

/** Client-side checks mirroring the PaymentRequest schema. Returns an error message per invalid field. */
export function validatePayment(
  method: PaymentMethod,
  fields: PaymentFields,
  now: Date = new Date(),
): PaymentErrors {
  const errors: PaymentErrors = {}
  if (isCardMethod(method)) {
    if (!/^[0-9]{13,19}$/.test(digitsOnly(fields.cardNumber))) {
      errors.cardNumber = 'Enter a card number of 13 to 19 digits'
    }
    if (!fields.nameOnCard.trim()) errors.nameOnCard = 'Enter the name on the card'
    else if (fields.nameOnCard.length > 100) errors.nameOnCard = 'Name must be at most 100 characters'
    if (!/^[0-9]{3,4}$/.test(fields.cvv)) errors.cvv = 'Enter a 3 or 4 digit CVV'
    const match = /^(0[1-9]|1[0-2])\/([0-9]{4})$/.exec(fields.expiry)
    if (!match) {
      errors.expiry = 'Use the format MM/YYYY'
    } else {
      const month = Number(match[1])
      const year = Number(match[2])
      if (year < now.getFullYear() || (year === now.getFullYear() && month < now.getMonth() + 1)) {
        errors.expiry = 'This card has expired'
      }
    }
  } else if (method === 'UPI') {
    if (!/^[\w.-]+@[\w.-]+$/.test(fields.upiId.trim())) errors.upiId = 'Enter a valid UPI id, e.g. name@upi'
  }
  return errors
}
