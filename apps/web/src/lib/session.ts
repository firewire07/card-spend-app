import type { Dispatch } from '@reduxjs/toolkit'

import { api } from './api-client'
import { signedIn, signedOut, type AuthResponse } from './auth-slice'

let inFlight: Promise<boolean> | null = null

// Callers share one request: the API treats a refresh token used twice as stolen and ends every session.
export function refreshSession(dispatch: Dispatch): Promise<boolean> {
  inFlight ??= api
    .post<AuthResponse>('/auth/refresh')
    .then((response) => {
      dispatch(signedIn(response.data))
      return true
    })
    .catch(() => {
      dispatch(signedOut())
      return false
    })
    .finally(() => {
      inFlight = null
    })
  return inFlight
}
