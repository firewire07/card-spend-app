import type { Merchant, NewMerchant } from '@/features/merchants/types'
import { baseApi } from '@/lib/base-api'
import type { Page } from '@/types/api'

export interface MerchantPageArgs {
  page: number // zero-based
  size: number
}

export const merchantsApi = baseApi.injectEndpoints({
  endpoints: (build) => ({
    getMerchants: build.query<Page<Merchant>, MerchantPageArgs>({
      query: ({ page, size }) => ({ url: '/merchants', params: { page, size } }),
      providesTags: ['Merchant'],
    }),
    getMerchant: build.query<Merchant, string>({
      query: (id) => ({ url: `/merchants/${id}` }),
      providesTags: (_result, _error, id) => [{ type: 'Merchant', id }],
    }),
    saveMerchant: build.mutation<Merchant, NewMerchant>({
      query: (merchant) => ({ url: '/merchants', method: 'POST', data: merchant }),
      invalidatesTags: ['Merchant'],
    }),
  }),
})

export const { useGetMerchantsQuery, useGetMerchantQuery, useSaveMerchantMutation } = merchantsApi
