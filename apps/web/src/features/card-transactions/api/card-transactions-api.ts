import type { CardTransaction, Conversion, NewCardTransaction } from '@/features/card-transactions/types'
import { baseApi } from '@/lib/base-api'
import type { Page } from '@/types/api'

export interface TransactionPageArgs {
  merchantId?: string
  cardLast4?: string
  page?: number
  size?: number
}

export interface CreateTransactionArgs {
  idempotencyKey: string
  transaction: NewCardTransaction
}

export const cardTransactionsApi = baseApi.injectEndpoints({
  endpoints: (build) => ({
    getTransactions: build.query<Page<CardTransaction>, TransactionPageArgs>({
      query: ({ merchantId, cardLast4, page, size }) => ({
        url: '/transactions',
        params: { merchantId, cardLast4, page, size },
      }),
      providesTags: ['Transaction'],
    }),
    getConversion: build.query<Conversion, { id: string; to: string }>({
      query: ({ id, to }) => ({ url: `/transactions/${id}/converted`, params: { to } }),
    }),
    createTransaction: build.mutation<CardTransaction, CreateTransactionArgs>({
      query: ({ idempotencyKey, transaction }) => ({
        url: '/transactions',
        method: 'POST',
        data: transaction,
        headers: { 'Idempotency-Key': idempotencyKey },
      }),
      invalidatesTags: ['Transaction'],
    }),
    reverseTransaction: build.mutation<CardTransaction, string>({
      query: (id) => ({ url: `/transactions/${id}/status`, method: 'PUT', data: { status: 'REVERSED' } }),
      invalidatesTags: ['Transaction'],
    }),
  }),
})

export const {
  useGetTransactionsQuery,
  useGetConversionQuery,
  useCreateTransactionMutation,
  useReverseTransactionMutation,
} = cardTransactionsApi
