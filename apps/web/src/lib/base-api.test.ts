import type { UnknownAction } from '@reduxjs/toolkit'
import type { AxiosResponse } from 'axios'
import { afterEach, describe, expect, it, vi } from 'vitest'

import { api, ApiRequestError } from './api-client'
import authReducer, { type AuthState } from './auth-slice'
import { axiosBaseQuery } from './base-api'

type QueryApi = Parameters<typeof axiosBaseQuery>[1]

const user = { id: 'u1', email: 'demo@example.com' }
const unauthorized = { status: 401, code: 'UNAUTHORIZED', message: 'Sign in to continue' }

function queryApi(accessToken: string | null = 'token-1') {
  let state: { auth: AuthState } = { auth: { accessToken, user: accessToken ? user : null } }
  return {
    signal: new AbortController().signal,
    getState: () => state,
    dispatch: (action: UnknownAction) => {
      state = { auth: authReducer(state.auth, action) }
      return action
    },
  } as unknown as QueryApi
}

function sentToken(call: number) {
  return vi.mocked(api.request).mock.calls[call][0].headers?.Authorization
}

describe('axiosBaseQuery', () => {
  afterEach(() => {
    vi.restoreAllMocks()
  })

  it('returns the response body as data', async () => {
    vi.spyOn(api, 'request').mockResolvedValue({ data: { totalElements: 3 } } as AxiosResponse)
    const queryApiStub = queryApi()

    const result = await axiosBaseQuery({ url: '/merchants', params: { size: 1 } }, queryApiStub, {})

    expect(result).toEqual({ data: { totalElements: 3 } })
    expect(api.request).toHaveBeenCalledWith(
      expect.objectContaining({ url: '/merchants', params: { size: 1 }, signal: queryApiStub.signal }),
    )
  })

  it('sends the access token as a bearer token', async () => {
    vi.spyOn(api, 'request').mockResolvedValue({ data: {} } as AxiosResponse)

    await axiosBaseQuery({ url: '/merchants' }, queryApi('token-1'), {})

    expect(sentToken(0)).toBe('Bearer token-1')
  })

  it('returns the API error as a plain object, so it can live in Redux state', async () => {
    const apiError = { status: 404, code: 'NOT_FOUND', message: 'Merchant not found' }
    vi.spyOn(api, 'request').mockRejectedValue(new ApiRequestError(apiError))

    const result = await axiosBaseQuery({ url: '/merchants/x' }, queryApi(), {})

    expect(result).toEqual({ error: apiError })
  })

  it('refreshes an expired token and retries once', async () => {
    vi.spyOn(api, 'request')
      .mockRejectedValueOnce(new ApiRequestError(unauthorized))
      .mockResolvedValueOnce({ data: { totalElements: 3 } } as AxiosResponse)
    vi.spyOn(api, 'post').mockResolvedValue({
      data: { accessToken: 'token-2', expiresIn: 900, user },
    } as AxiosResponse)

    const result = await axiosBaseQuery({ url: '/merchants' }, queryApi('token-1'), {})

    expect(result).toEqual({ data: { totalElements: 3 } })
    expect(sentToken(1)).toBe('Bearer token-2')
  })

  it('signs out and returns the 401 when the refresh fails', async () => {
    vi.spyOn(api, 'request').mockRejectedValue(new ApiRequestError(unauthorized))
    vi.spyOn(api, 'post').mockRejectedValue(
      new ApiRequestError({ status: 401, code: 'INVALID_REFRESH_TOKEN', message: 'Invalid refresh token' }),
    )
    const queryApiStub = queryApi('token-1')

    const result = await axiosBaseQuery({ url: '/merchants' }, queryApiStub, {})

    expect(result).toEqual({ error: unauthorized })
    expect(api.request).toHaveBeenCalledTimes(1)
    expect(queryApiStub.getState()).toEqual({ auth: { accessToken: null, user: null } })
  })

  it('does not try to refresh when nobody is signed in', async () => {
    const wrongPassword = { status: 401, code: 'INVALID_CREDENTIALS', message: 'Invalid email or password' }
    vi.spyOn(api, 'request').mockRejectedValue(new ApiRequestError(wrongPassword))
    vi.spyOn(api, 'post')

    const result = await axiosBaseQuery({ url: '/auth/login', method: 'POST' }, queryApi(null), {})

    expect(result).toEqual({ error: wrongPassword })
    expect(api.post).not.toHaveBeenCalled()
  })
})
