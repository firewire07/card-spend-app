import type { Merchant } from '@/features/merchants/types'
import { baseApi } from '@/lib/base-api'
import type { Page } from '@/types/api'

export interface MerchantPageArgs {
  page: number // zero-based
  size: number
}

export const merchantsApi = baseApi.injectEndpoints({
  endpoints: (build) => ({
    // Newest first (the API's default sort). Each page is cached by its args.
    getMerchants: build.query<Page<Merchant>, MerchantPageArgs>({
      query: ({ page, size }) => ({ url: '/merchants', params: { page, size } }),
      providesTags: ['Merchant'],
    }),
  }),
})

export const { useGetMerchantsQuery } = merchantsApi
