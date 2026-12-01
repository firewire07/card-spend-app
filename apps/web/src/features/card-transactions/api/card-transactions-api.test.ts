import { configureStore } from '@reduxjs/toolkit'
import type { AxiosRequestConfig, AxiosResponse } from 'axios'
import { afterEach, describe, expect, it, vi } from 'vitest'

import { cardTransactionsApi } from '@/features/card-transactions/api/card-transactions-api'
import type { CardTransaction } from '@/features/card-transactions/types'
import { api, ApiRequestError } from '@/lib/api-client'
import authReducer from '@/lib/auth-slice'
import { baseApi } from '@/lib/base-api'
import type { Page } from '@/types/api'

const transaction: CardTransaction = {
  id: 't-1',
  merchantId: 'm-1',
  merchantName: 'Bangsar Coffee House',
  cardLast4: '4821',
  amount: 18.5,
  currency: 'MYR',
  transactedAt: '2026-11-30T03:00:00Z',
  status: 'AUTHORISED',
  createdAt: '2026-11-30T03:00:00Z',
  updatedAt: '2026-11-30T03:00:00Z',
}

const emptyPage: Page<CardTransaction> = {
  content: [],
  page: 0,
  totalElements: 0,
  totalPages: 0,
  first: true,
  last: true,
}

function setup() {
  return configureStore({
    reducer: { auth: authReducer, [baseApi.reducerPath]: baseApi.reducer },
    middleware: (getDefaultMiddleware) => getDefaultMiddleware().concat(baseApi.middleware),
  })
}

function requests(method?: string) {
  return vi.mocked(api.request).mock.calls.filter(([config]) => config.method === method)
}

describe('cardTransactionsApi', () => {
  afterEach(() => {
    vi.restoreAllMocks()
  })

  it('sends the idempotency key with a payment and refreshes the transaction list', async () => {
    vi.spyOn(api, 'request').mockImplementation(async (config: AxiosRequestConfig) => {
      return { data: config.method === 'POST' ? transaction : emptyPage } as AxiosResponse
    })
    const store = setup()
    const list = store.dispatch(cardTransactionsApi.endpoints.getTransactions.initiate({ merchantId: 'm-1' }))
    await list

    await store
      .dispatch(
        cardTransactionsApi.endpoints.createTransaction.initiate({
          idempotencyKey: 'key-1',
          transaction: { merchantId: 'm-1', cardLast4: '4821', amount: 18.5, currency: 'MYR' },
        }),
      )
      .unwrap()

    expect(requests('POST')[0][0]).toMatchObject({ headers: { 'Idempotency-Key': 'key-1' } })
    await vi.waitFor(() => expect(requests(undefined)).toHaveLength(2))
    list.unsubscribe()
  })

  it('refreshes the list even when a reversal is rejected as a conflict', async () => {
    vi.spyOn(api, 'request').mockImplementation(async (config: AxiosRequestConfig) => {
      if (config.method === 'PUT') {
        throw new ApiRequestError({ status: 409, code: 'INVALID_STATE', message: 'Already reversed' })
      }
      return { data: emptyPage } as AxiosResponse
    })
    const store = setup()
    const list = store.dispatch(cardTransactionsApi.endpoints.getTransactions.initiate({}))
    await list

    const result = await store.dispatch(cardTransactionsApi.endpoints.reverseTransaction.initiate('t-1'))

    expect(result.error).toMatchObject({ code: 'INVALID_STATE' })
    await vi.waitFor(() => expect(requests(undefined)).toHaveLength(2))
    list.unsubscribe()
  })
})
