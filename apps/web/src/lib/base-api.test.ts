import type { AxiosResponse } from 'axios'
import { afterEach, describe, expect, it, vi } from 'vitest'

import { api, ApiRequestError } from './api-client'
import { axiosBaseQuery } from './base-api'

const queryApi = { signal: new AbortController().signal } as Parameters<typeof axiosBaseQuery>[1]

describe('axiosBaseQuery', () => {
  afterEach(() => {
    vi.restoreAllMocks()
  })

  it('returns the response body as data', async () => {
    vi.spyOn(api, 'request').mockResolvedValue({ data: { totalElements: 3 } } as AxiosResponse)

    const result = await axiosBaseQuery({ url: '/merchants', params: { size: 1 } }, queryApi, {})

    expect(result).toEqual({ data: { totalElements: 3 } })
    expect(api.request).toHaveBeenCalledWith(
      expect.objectContaining({ url: '/merchants', params: { size: 1 }, signal: queryApi.signal }),
    )
  })

  it('returns the API error as a plain object, so it can live in Redux state', async () => {
    const apiError = { status: 404, code: 'NOT_FOUND', message: 'Merchant not found' }
    vi.spyOn(api, 'request').mockRejectedValue(new ApiRequestError(apiError))

    const result = await axiosBaseQuery({ url: '/merchants/x' }, queryApi, {})

    expect(result).toEqual({ error: apiError })
  })
})
