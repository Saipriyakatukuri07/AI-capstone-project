import { describe, expect, it } from 'vitest'
import { formatDeliveryDate, formatPrice } from './format'

describe('formatPrice', () => {
  it('formats whole rupee amounts without decimals', () => {
    expect(formatPrice(149)).toBe('₹149')
    expect(formatPrice(0)).toBe('₹0')
  })

  it('keeps decimals for fractional amounts or when requested', () => {
    expect(formatPrice(60.96)).toBe('₹60.96')
    expect(formatPrice(508, true)).toBe('₹508.00')
  })

  it('uses Indian digit grouping', () => {
    expect(formatPrice(100000)).toBe('₹1,00,000')
  })
})

describe('formatDeliveryDate', () => {
  it('formats an ISO date as "Day, D Mon" without timezone shifts', () => {
    expect(formatDeliveryDate('2026-07-21')).toBe('Tue, 21 Jul')
    expect(formatDeliveryDate('2026-01-01')).toBe('Thu, 1 Jan')
  })
})
