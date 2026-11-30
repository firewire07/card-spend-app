import { describe, expect, it } from 'vitest'

import { toNewTransaction, validatePayment, violationErrors } from '@/features/card-transactions/utils/payment-form'

describe('validatePayment', () => {
  it('accepts 4 digits and an amount with up to 2 decimals', () => {
    expect(validatePayment({ cardLast4: '4821', amount: '18.50', currency: 'MYR' })).toEqual({})
  })

  it.each(['482', '48a1', '48211', ''])('rejects card last 4 "%s"', (cardLast4) => {
    expect(validatePayment({ cardLast4, amount: '1', currency: 'MYR' }).cardLast4).toBeDefined()
  })

  it.each(['0', '0.00', '-5', '1.234', 'abc', ''])('rejects amount "%s"', (amount) => {
    expect(validatePayment({ cardLast4: '4821', amount, currency: 'MYR' }).amount).toBeDefined()
  })
})

describe('violationErrors', () => {
  it('maps API field violations to form fields and ignores unknown fields', () => {
    const errors = violationErrors([
      { field: 'amount', message: 'must be greater than or equal to 0.01' },
      { field: 'merchantId', message: 'must not be null' },
    ])

    expect(errors).toEqual({ amount: 'must be greater than or equal to 0.01' })
  })
})

describe('toNewTransaction', () => {
  it('trims and converts the amount', () => {
    expect(toNewTransaction('m-1', { cardLast4: '4821', amount: ' 12.5 ', currency: 'USD' })).toEqual({
      merchantId: 'm-1',
      cardLast4: '4821',
      amount: 12.5,
      currency: 'USD',
    })
  })
})
