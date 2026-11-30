import type { CardTransaction } from '@/features/card-transactions/types'
import { baseApi } from '@/lib/base-api'
import type { Page } from '@/types/api'

export interface TransactionPageArgs {
  merchantId?: string
  page?: number
  size?: number
}

export const cardTransactionsApi = baseApi.injectEndpoints({
  endpoints: (build) => ({
    getTransactions: build.query<Page<CardTransaction>, TransactionPageArgs>({
      query: ({ merchantId, page, size }) => ({ url: '/transactions', params: { merchantId, page, size } }),
    }),
  }),
})

export const { useGetTransactionsQuery } = cardTransactionsApi
