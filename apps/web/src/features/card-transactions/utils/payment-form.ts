import type { NewCardTransaction } from '@/features/card-transactions/types'
import type { ApiError } from '@/types/api'

export const PAYMENT_CURRENCIES = ['MYR', 'SGD', 'USD', 'EUR', 'GBP', 'JPY', 'THB']

export interface PaymentFormValues {
  cardLast4: string
  amount: string
  currency: string
}

export type PaymentFormErrors = Partial<Record<keyof PaymentFormValues, string>>

const FORM_FIELDS: (keyof PaymentFormValues)[] = ['cardLast4', 'amount', 'currency']
const AMOUNT_PATTERN = /^\d+(\.\d{1,2})?$/

export function isCardLast4(value: string) {
  return /^\d{4}$/.test(value)
}

export function validatePayment(values: PaymentFormValues): PaymentFormErrors {
  const errors: PaymentFormErrors = {}
  if (!isCardLast4(values.cardLast4)) {
    errors.cardLast4 = 'Enter exactly 4 digits'
  }
  const amount = values.amount.trim()
  if (!AMOUNT_PATTERN.test(amount) || Number(amount) <= 0) {
    errors.amount = 'Enter an amount above 0 with up to 2 decimals'
  }
  return errors
}

export function violationErrors(violations: ApiError['violations'] = []): PaymentFormErrors {
  const errors: PaymentFormErrors = {}
  for (const { field, message } of violations) {
    const name = FORM_FIELDS.find((candidate) => candidate === field)
    if (name) {
      errors[name] = message
    }
  }
  return errors
}

export function toNewTransaction(merchantId: string, values: PaymentFormValues): NewCardTransaction {
  return {
    merchantId,
    cardLast4: values.cardLast4,
    amount: Number(values.amount.trim()),
    currency: values.currency,
  }
}
