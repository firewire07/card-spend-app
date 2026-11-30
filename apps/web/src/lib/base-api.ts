import { createApi, type BaseQueryFn } from '@reduxjs/toolkit/query/react'
import type { AxiosRequestConfig } from 'axios'

import type { ApiError } from '@/types/api'
import { api, ApiRequestError, toApiError } from './api-client'

export type AxiosQueryArgs = Pick<AxiosRequestConfig, 'url' | 'method' | 'params' | 'data' | 'headers'>

// RTK Query calls this for every endpoint, so all requests go through the one axios instance
// and its interceptors (correlation id, error mapping). The signal lets RTK Query cancel requests.
export const axiosBaseQuery: BaseQueryFn<AxiosQueryArgs, unknown, ApiError> = async (args, { signal }) => {
  try {
    const response = await api.request({ ...args, signal })
    return { data: response.data }
  } catch (error) {
    return { error: error instanceof ApiRequestError ? error.error : toApiError(error) }
  }
}

// One API slice for our backend. It starts empty: each feature adds its endpoints with injectEndpoints,
// so the API code lives with the feature that uses it.
export const baseApi = createApi({
  reducerPath: 'api',
  baseQuery: axiosBaseQuery,
  // A mutation that invalidates 'Merchant' makes every query that provides 'Merchant' refetch.
  tagTypes: ['Merchant', 'Transaction'],
  endpoints: () => ({}),
})
