export type TransactionStatus = 'AUTHORISED' | 'REVERSED'

export interface CardTransaction {
  id: string
  merchantId: string
  merchantName: string
  cardLast4: string
  amount: number
  currency: string
  transactedAt: string
  status: TransactionStatus
  createdAt: string
  updatedAt: string
}

export interface NewCardTransaction {
  merchantId: string
  cardLast4: string
  amount: number
  currency: string
}

export interface Conversion {
  transactionId: string
  amount: number
  currency: string
  convertedAmount: number
  convertedCurrency: string
  rate: number
  rateDate: string
}

export interface MerchantRef {
  id: string
  name: string
}
