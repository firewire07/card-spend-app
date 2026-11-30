import CreditCardIcon from '@mui/icons-material/CreditCard'
import AppBar from '@mui/material/AppBar'
import Box from '@mui/material/Box'
import Button from '@mui/material/Button'
import Container from '@mui/material/Container'
import LinearProgress from '@mui/material/LinearProgress'
import Toolbar from '@mui/material/Toolbar'
import Typography from '@mui/material/Typography'
import { NavLink, Outlet, useNavigation } from 'react-router'

import { ApiStatus } from '@/features/api-status/components/api-status'

// NavLink adds the "active" class to the link for the current page.
const navButtonSx = { '&.active': { bgcolor: 'rgba(255, 255, 255, 0.16)' } }

export function RootLayout() {
  // "loading" while a lazy page chunk downloads after a click.
  const navigation = useNavigation()

  return (
    <Box sx={{ minHeight: '100vh', bgcolor: 'grey.100' }}>
      <AppBar position="relative" elevation={0}>
        <Toolbar sx={{ gap: 1 }}>
          <CreditCardIcon />
          <Typography variant="h6" component="h1" sx={{ mr: 2 }}>
            Card Spend
          </Typography>
          <Button color="inherit" component={NavLink} to="/" end sx={navButtonSx}>
            Search
          </Button>
          <Button color="inherit" component={NavLink} to="/merchants" sx={navButtonSx}>
            Saved merchants
          </Button>
          <Box sx={{ flexGrow: 1 }} />
          <ApiStatus />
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
