import type { AxiosResponse } from 'axios'
import { afterEach, describe, expect, it, vi } from 'vitest'

import { api, ApiRequestError } from './api-client'
import { signedIn, signedOut } from './auth-slice'
import { refreshSession } from './session'

const session = { accessToken: 'token-2', expiresIn: 900, user: { id: 'u1', email: 'demo@example.com' } }

describe('refreshSession', () => {
  afterEach(() => {
    vi.restoreAllMocks()
  })

  it('stores the new token and reports success', async () => {
    vi.spyOn(api, 'post').mockResolvedValue({ data: session } as AxiosResponse)
    const dispatch = vi.fn()

    await expect(refreshSession(dispatch)).resolves.toBe(true)

    expect(api.post).toHaveBeenCalledWith('/auth/refresh')
    expect(dispatch).toHaveBeenCalledWith(signedIn(session))
  })

  it('sends one request when several callers refresh at once', async () => {
    vi.spyOn(api, 'post').mockResolvedValue({ data: session } as AxiosResponse)
    const dispatch = vi.fn()

    const results = await Promise.all([refreshSession(dispatch), refreshSession(dispatch)])

    expect(results).toEqual([true, true])
    expect(api.post).toHaveBeenCalledTimes(1)
  })

  it('signs out when the refresh cookie is rejected', async () => {
    vi.spyOn(api, 'post').mockRejectedValue(
      new ApiRequestError({ status: 401, code: 'INVALID_REFRESH_TOKEN', message: 'Invalid refresh token' }),
    )
    const dispatch = vi.fn()

    await expect(refreshSession(dispatch)).resolves.toBe(false)

    expect(dispatch).toHaveBeenCalledWith(signedOut())
  })
})
