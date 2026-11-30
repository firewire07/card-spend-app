import { baseApi } from '@/lib/base-api'
import type { Page } from '@/types/api'

export const apiStatusApi = baseApi.injectEndpoints({
  endpoints: (build) => ({
    getSavedMerchantCount: build.query<number, void>({
      query: () => ({ url: '/merchants', params: { size: 1 } }),
      transformResponse: (page: Page<unknown>) => page.totalElements,
      providesTags: ['Merchant'],
    }),
  }),
})

export const { useGetSavedMerchantCountQuery } = apiStatusApi
