import CreditCardIcon from '@mui/icons-material/CreditCard'
import Paper from '@mui/material/Paper'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'
import { useNavigate, useSearchParams } from 'react-router'

import { LoginForm } from '@/features/auth/components/login-form'

// Only paths on this site, so a crafted link can't send the user somewhere else after sign-in.
function safeRedirect(target: string | null) {
  return target?.startsWith('/') && !target.startsWith('//') ? target : '/'
}

export function LoginRoute() {
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const redirectTo = safeRedirect(searchParams.get('redirectTo'))

  return (
    <Stack sx={{ minHeight: '100vh', alignItems: 'center', justifyContent: 'center', bgcolor: 'grey.100', p: 2 }}>
      <Paper sx={{ p: 4, width: '100%', maxWidth: 400 }}>
        <Stack spacing={3}>
          <Stack direction="row" spacing={1} sx={{ alignItems: 'center' }}>
            <CreditCardIcon color="primary" />
            <Typography variant="h5" component="h1">
              Card Spend
            </Typography>
          </Stack>
          <Typography color="text.secondary">Sign in to continue.</Typography>
          <LoginForm onSuccess={() => navigate(redirectTo, { replace: true })} />
        </Stack>
      </Paper>
    </Stack>
  )
}
