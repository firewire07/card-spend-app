import type { AuthResponse } from '@/lib/auth-slice'
import { baseApi } from '@/lib/base-api'

export interface LoginRequest {
  email: string
  password: string
}

export const authApi = baseApi.injectEndpoints({
  endpoints: (build) => ({
    login: build.mutation<AuthResponse, LoginRequest>({
      query: (credentials) => ({ url: '/auth/login', method: 'POST', data: credentials }),
    }),
    logout: build.mutation<void, void>({
      query: () => ({ url: '/auth/logout', method: 'POST' }),
    }),
  }),
})

export const { useLoginMutation, useLogoutMutation } = authApi
