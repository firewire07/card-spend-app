import LogoutIcon from '@mui/icons-material/Logout'
import Box from '@mui/material/Box'
import Button from '@mui/material/Button'

import { useLogoutMutation } from '@/features/auth/api/auth-api'
import { useAppDispatch } from '@/hooks/redux'
import { signedOut } from '@/lib/auth-slice'
import { baseApi } from '@/lib/base-api'

export function LogoutButton() {
  const dispatch = useAppDispatch()
  const [logout, { isLoading }] = useLogoutMutation()

  async function handleClick() {
    // Sign out here even if the API call fails, so the user is never stuck signed in.
    await logout()
    dispatch(signedOut())
    dispatch(baseApi.util.resetApiState())
  }

  return (
    <Button
      color="inherit"
      aria-label="Log out"
      loading={isLoading}
      onClick={handleClick}
      sx={{ minWidth: 0, whiteSpace: 'nowrap', flexShrink: 0 }}
    >
      <LogoutIcon fontSize="small" />
    </Button>
  )
}
