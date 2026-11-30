// Same shape as ApiError in the Spring API.
export interface ApiError {
  status: number
  code: string
  message: string
  path?: string
  correlationId?: string
  violations?: { field: string; message: string }[]
}

export class ApiRequestError extends Error {
  readonly error: ApiError

  constructor(error: ApiError) {
    super(error.message)
    this.name = 'ApiRequestError'
    this.error = error
  }
}

export async function getJson<T>(path: string, signal?: AbortSignal): Promise<T> {
  const response = await fetch(path, { headers: { Accept: 'application/json' }, signal })
  if (!response.ok) {
    throw new ApiRequestError(await readError(response))
  }
  return (await response.json()) as T
}

async function readError(response: Response): Promise<ApiError> {
  try {
    return (await response.json()) as ApiError
  } catch {
    // Not our JSON, e.g. the proxy answering 502 because the API is down.
    return { status: response.status, code: 'HTTP_' + response.status, message: response.statusText || 'Request failed' }
  }
}
