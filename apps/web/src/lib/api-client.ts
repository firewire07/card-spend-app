import axios, { AxiosError } from 'axios'

import type { ApiError } from '@/types/api'

export class ApiRequestError extends Error {
  readonly error: ApiError

  constructor(error: ApiError) {
    super(error.message)
    this.name = 'ApiRequestError'
    this.error = error
  }
}

export const api = axios.create({
  baseURL: '/api/v1', // relative: the Vite proxy (dev) or nginx (Docker) forwards it to the API
  timeout: 10_000,
  headers: { Accept: 'application/json' },
})

// Send our own id so a browser error can be matched to the API log line.
api.interceptors.request.use((request) => {
  request.headers.set('X-Correlation-Id', crypto.randomUUID())
  return request
})

// Every failure leaves here as an ApiRequestError, so components never need to know axios error shapes.
api.interceptors.response.use(
  (response) => response,
  (error: unknown) => {
    if (axios.isCancel(error)) {
      return Promise.reject(error) // an aborted request is not an API error
    }
    return Promise.reject(new ApiRequestError(toApiError(error)))
  },
)

export function toApiError(error: unknown): ApiError {
  if (error instanceof AxiosError) {
    const body: unknown = error.response?.data
    if (isApiError(body)) {
      return body
    }
    if (error.response) {
      // Not our JSON, e.g. the proxy answering 502 because the API is down.
      const status = error.response.status
      return { status, code: 'HTTP_' + status, message: error.response.statusText || 'Request failed' }
    }
    if (error.code === AxiosError.ECONNABORTED || error.code === AxiosError.ETIMEDOUT) {
      return { status: 0, code: 'TIMEOUT', message: 'The server took too long to answer' }
    }
  }
  return { status: 0, code: 'NETWORK_ERROR', message: 'Could not reach the server' }
}

function isApiError(body: unknown): body is ApiError {
  return typeof body === 'object' && body !== null && 'code' in body && 'message' in body && 'status' in body
}
