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
