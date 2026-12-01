import { LogoutButton } from '@/features/auth/components/logout-button'
import { useAppSelector } from '@/hooks/redux'
import { selectCurrentUser } from '@/lib/auth-slice'
import CreditCardIcon from '@mui/icons-material/CreditCard'
import AppBar from '@mui/material/AppBar'
import Box from '@mui/material/Box'
import Button from '@mui/material/Button'
import Container from '@mui/material/Container'
import LinearProgress from '@mui/material/LinearProgress'
import Toolbar from '@mui/material/Toolbar'
import Typography from '@mui/material/Typography'
import { Navigate, NavLink, Outlet, useLocation, useNavigation } from 'react-router'

// NavLink adds the "active" class to the link for the current page.
const navButtonSx = {
  whiteSpace: 'nowrap',
  flexShrink: 0,
  minWidth: 0,
  px: { xs: 0.75, sm: 1 },
  '&.active': { bgcolor: 'rgba(0, 0, 0, 0.1)', color: '#1f4e79' }
 }

export function RootLayout() {
  // "loading" while a lazy page chunk downloads after a click.
  const navigation = useNavigation();
  const location = useLocation();
  const user = useAppSelector(selectCurrentUser);

  if (!user) {
    const redirectTo = encodeURIComponent(location.pathname + location.search);
    return <Navigate to={`/login?redirectTo=${redirectTo}`} replace />
  }

  return (
    <Box sx={{ minHeight: '100vh', bgcolor: 'grey.100' }}>
      <AppBar position="relative" elevation={0} sx={{ bgcolor: '#FEC32F', color: '#1f4e79' }}>
        <Toolbar sx={{ gap: { xs: 0.5, sm: 1 } }}>
          <CreditCardIcon sx={{ display: { xs: 'none', sm: 'block' } }} />
          <Typography
            variant="h6"
            component="h1"
            sx={{ mr: 2, whiteSpace: 'nowrap', display: { xs: 'none', sm: 'block' } }}
          >
            Card Spend
          </Typography>
          <Button color="inherit" component={NavLink} to="/" end sx={navButtonSx}>
            Search
          </Button>
          <Button color="inherit" component={NavLink} to="/merchants" sx={navButtonSx}>
            Merchants
          </Button>
          <Button color="inherit" component={NavLink} to="/transactions" sx={navButtonSx}>
            Transactions
          </Button>
          <Box sx={{ flexGrow: 1 }} />
          <Typography variant="body2" noWrap sx={{ display: { xs: 'none', sm: 'block' } }}>{user.email}</Typography>
          <LogoutButton />
        </Toolbar>
        {navigation.state === 'loading' && (
          <LinearProgress color="secondary" sx={{ position: 'absolute', bottom: 0, left: 0, right: 0 }} />
        )}
      </AppBar>

      <Container maxWidth="lg" sx={{ py: 3 }}>
        <Outlet />
      </Container>
    </Box>
  )
}
