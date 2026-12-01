import { describe, expect, it } from 'vitest'

import reducer, { selectAccessToken, selectCurrentUser, signedIn, signedOut } from './auth-slice'

const user = { id: 'u1', email: 'demo@example.com' }

describe('auth slice', () => {
  it('keeps the token and user after sign-in', () => {
    const auth = reducer(undefined, signedIn({ accessToken: 'token-1', expiresIn: 900, user }))

    expect(selectAccessToken({ auth })).toBe('token-1')
    expect(selectCurrentUser({ auth })).toEqual(user)
  })

  it('forgets both after sign-out', () => {
    const signedInState = reducer(undefined, signedIn({ accessToken: 'token-1', expiresIn: 900, user }))

    const auth = reducer(signedInState, signedOut())

    expect(auth).toEqual({ accessToken: null, user: null })
  })
})
