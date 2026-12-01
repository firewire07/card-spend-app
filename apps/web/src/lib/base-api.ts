import { createApi, type BaseQueryFn } from '@reduxjs/toolkit/query/react'
import type { AxiosRequestConfig } from 'axios'

import type { RootState } from '@/app/store'
import type { ApiError } from '@/types/api'
import { api, ApiRequestError, toApiError } from './api-client'
import { selectAccessToken } from './auth-slice'
import { refreshSession } from './session'

export type AxiosQueryArgs = Pick<AxiosRequestConfig, 'url' | 'method' | 'params' | 'data' | 'headers'>

type QueryResult = { data: unknown } | { error: ApiError }

async function send(args: AxiosQueryArgs, signal: AbortSignal, token: string | null): Promise<QueryResult> {
  try {
    const headers = token ? { ...args.headers, Authorization: `Bearer ${token}` } : args.headers
    const response = await api.request({ ...args, headers, signal })
    return { data: response.data }
  } catch (error) {
    return { error: error instanceof ApiRequestError ? error.error : toApiError(error) }
  }
}

// RTK Query calls this for every endpoint, so all requests go through the one axios instance
// and its interceptors (correlation id, error mapping). The signal lets RTK Query cancel requests.
export const axiosBaseQuery: BaseQueryFn<AxiosQueryArgs, unknown, ApiError> = async (
  args,
  { signal, dispatch, getState },
) => {
  const token = selectAccessToken(getState() as RootState)
  const result = await send(args, signal, token)
  if (!('error' in result) || result.error.status !== 401 || !token) {
    return result
  }

  // Another request may have refreshed the token while this one was waiting.
  const alreadyRefreshed = selectAccessToken(getState() as RootState) !== token
  if (!alreadyRefreshed && !(await refreshSession(dispatch))) {
    return result
  }
  const freshToken = selectAccessToken(getState() as RootState)
  return freshToken ? send(args, signal, freshToken) : result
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
