import CreditCardIcon from '@mui/icons-material/CreditCard'
import AppBar from '@mui/material/AppBar'
import Box from '@mui/material/Box'
import Container from '@mui/material/Container'
import Paper from '@mui/material/Paper'
import Stack from '@mui/material/Stack'
import Toolbar from '@mui/material/Toolbar'
import Typography from '@mui/material/Typography'

import { SearchBox } from '../features/places/SearchBox'
import { SearchHistoryList } from '../features/searchHistory/SearchHistoryList'
import { ApiStatus } from '../shared/api/ApiStatus'

export default function App() {
  return (
    <Box sx={{ minHeight: '100vh', bgcolor: 'grey.100' }}>
      <AppBar position="static" elevation={0}>
        <Toolbar sx={{ gap: 1 }}>
          <CreditCardIcon />
          <Typography variant="h6" component="h1" sx={{ flexGrow: 1 }}>
            Card Spend
          </Typography>
          <ApiStatus />
        </Toolbar>
      </AppBar>

      <Container maxWidth="lg" sx={{ py: 3 }}>
        <Stack direction={{ xs: 'column', md: 'row' }} spacing={3} sx={{ alignItems: 'flex-start' }}>
          <Paper sx={{ p: 2, flex: 2, width: '100%' }}>
            <Typography variant="subtitle1" component="h2" gutterBottom>
              Find a merchant
            </Typography>
            <SearchBox />
          </Paper>
          <Paper sx={{ p: 2, flex: 1, width: '100%' }}>
            <SearchHistoryList />
          </Paper>
        </Stack>
      </Container>
    </Box>
  )
}
