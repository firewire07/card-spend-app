import { AxiosError, AxiosHeaders, type AxiosResponse } from 'axios'
import { describe, expect, it } from 'vitest'

import { toApiError } from './api-client'

function failedWith(status: number, data: unknown, statusText = ''): AxiosError {
  const config = { headers: new AxiosHeaders() }
  const response = { status, statusText, data, headers: {}, config } as AxiosResponse
  return new AxiosError('Request failed', AxiosError.ERR_BAD_RESPONSE, config, null, response)
}

describe('toApiError', () => {
  it('keeps the error body the API sent', () => {
    const body = { status: 404, code: 'NOT_FOUND', message: 'Merchant not found', correlationId: 'abc' }

    expect(toApiError(failedWith(404, body))).toEqual(body)
  })

  it('builds an error from the status when the body is not ours', () => {
    expect(toApiError(failedWith(502, '<html>Bad Gateway</html>', 'Bad Gateway'))).toEqual({
      status: 502,
      code: 'HTTP_502',
      message: 'Bad Gateway',
    })
  })

  it('reports a timeout', () => {
    const timeout = new AxiosError('timeout of 10000ms exceeded', AxiosError.ECONNABORTED)

    expect(toApiError(timeout)).toMatchObject({ code: 'TIMEOUT' })
  })

  it('reports a network error when there is no response', () => {
    expect(toApiError(new AxiosError('Network Error', AxiosError.ERR_NETWORK))).toMatchObject({
      status: 0,
      code: 'NETWORK_ERROR',
    })
  })
})
