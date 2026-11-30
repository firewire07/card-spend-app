import CircularProgress from '@mui/material/CircularProgress'
import Stack from '@mui/material/Stack'

// Shown while the first lazy-loaded page downloads.
export function PageLoader() {
  return (
    <Stack sx={{ minHeight: '100vh', alignItems: 'center', justifyContent: 'center' }}>
      <CircularProgress aria-label="Loading page" />
    </Stack>
  )
}
