import { createSlice, type PayloadAction } from '@reduxjs/toolkit'

export interface User {
  id: string
  email: string
}

export interface AuthResponse {
  accessToken: string
  expiresIn: number
  user: User
}

export interface AuthState {
  accessToken: string | null
  user: User | null
}

const initialState: AuthState = { accessToken: null, user: null }

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    signedIn(state, action: PayloadAction<AuthResponse>) {
      state.accessToken = action.payload.accessToken
      state.user = action.payload.user
    },
    signedOut() {
      return initialState
    },
  },
  selectors: {
    selectAccessToken: (state) => state.accessToken,
    selectCurrentUser: (state) => state.user,
  },
})

export const { signedIn, signedOut } = authSlice.actions
export const { selectAccessToken, selectCurrentUser } = authSlice.selectors
export default authSlice.reducer
