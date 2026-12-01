import Alert from '@mui/material/Alert'
import Button from '@mui/material/Button'
import Stack from '@mui/material/Stack'
import TextField from '@mui/material/TextField'
import type { FormEvent } from 'react'

import { ApiErrorAlert } from '@/components/api-error-alert'
import { useLoginMutation } from '@/features/auth/api/auth-api'
import { useAppDispatch } from '@/hooks/redux'
import { signedIn } from '@/lib/auth-slice'

interface LoginFormProps {
  onSuccess: () => void
}

export function LoginForm({ onSuccess }: LoginFormProps) {
  const dispatch = useAppDispatch()
  const [login, { isLoading, error }] = useLoginMutation()

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const result = await login({
      email: String(form.get('email')),
      password: String(form.get('password')),
    })
    if (result.data) {
      dispatch(signedIn(result.data))
      onSuccess()
    }
  }

  return (
    <Stack component="form" spacing={2} onSubmit={handleSubmit}>
      {error &&
        (error.code === 'INVALID_CREDENTIALS' ? (
          <Alert severity="error">Email or password is incorrect.</Alert>
        ) : (
          <ApiErrorAlert error={error} action="sign in" />
        ))}
      <TextField name="email" type="email" label="Email" autoComplete="username" required autoFocus />
      <TextField name="password" type="password" label="Password" autoComplete="current-password" required />
      <Button type="submit" variant="contained" size="large" loading={isLoading}>
        Sign in
      </Button>
    </Stack>
  )
}
