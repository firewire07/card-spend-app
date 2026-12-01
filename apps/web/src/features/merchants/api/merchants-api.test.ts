import { configureStore } from '@reduxjs/toolkit'
import type { AxiosRequestConfig, AxiosResponse } from 'axios'
import { afterEach, describe, expect, it, vi } from 'vitest'

import { merchantsApi } from '@/features/merchants/api/merchants-api'
import type { Merchant, NewMerchant } from '@/features/merchants/types'
import { api, ApiRequestError } from '@/lib/api-client'
import authReducer from '@/lib/auth-slice'
import { baseApi } from '@/lib/base-api'
import type { Page } from '@/types/api'

const newMerchant: NewMerchant = {
  googlePlaceId: 'p-1',
  name: 'Starbucks KLCC',
  address: 'Jalan Ampang',
  latitude: 3.158,
  longitude: 101.712,
  placeType: 'cafe',
}

const saved: Merchant = {
  id: 'm-1',
  googlePlaceId: 'p-1',
  name: 'Starbucks KLCC',
  address: 'Jalan Ampang',
  latitude: 3.158,
  longitude: 101.712,
  category: 'FOOD',
  createdAt: '2026-11-30T03:00:00Z',
}

function pageOf(content: Merchant[]): Page<Merchant> {
  return { content, page: 0, totalElements: content.length, totalPages: 1, first: true, last: true }
}

function setup() {
  return configureStore({
    reducer: { auth: authReducer, [baseApi.reducerPath]: baseApi.reducer },
    middleware: (getDefaultMiddleware) => getDefaultMiddleware().concat(baseApi.middleware),
  })
}

function listRequests() {
  return vi.mocked(api.request).mock.calls.filter(([config]) => config.method === undefined)
}

describe('merchantsApi', () => {
  afterEach(() => {
    vi.restoreAllMocks()
  })

  it('refetches the saved merchant list after a merchant is saved', async () => {
    let merchants: Merchant[] = []
    vi.spyOn(api, 'request').mockImplementation(async (config: AxiosRequestConfig) => {
      if (config.method === 'POST') {
        merchants = [saved]
        return { data: saved } as AxiosResponse
      }
      return { data: pageOf(merchants) } as AxiosResponse
    })
    const store = setup()
    const list = store.dispatch(merchantsApi.endpoints.getMerchants.initiate({ page: 0, size: 10 }))
    await list

    await store.dispatch(merchantsApi.endpoints.saveMerchant.initiate(newMerchant)).unwrap()

    await vi.waitFor(() => expect(listRequests()).toHaveLength(2))
    await vi.waitFor(() =>
      expect(merchantsApi.endpoints.getMerchants.select({ page: 0, size: 10 })(store.getState()).data?.totalElements).toBe(1),
    )
    list.unsubscribe()
  })

  it('returns the API code when the place is already saved', async () => {
    vi.spyOn(api, 'request').mockRejectedValue(
      new ApiRequestError({ status: 409, code: 'DUPLICATE_MERCHANT', message: 'Merchant already saved' }),
    )
    const store = setup()

    const result = await store.dispatch(merchantsApi.endpoints.saveMerchant.initiate(newMerchant))

    expect(result.error).toMatchObject({ status: 409, code: 'DUPLICATE_MERCHANT' })
  })
})
