import Button from '@mui/material/Button'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'
import { Link } from 'react-router'

export function NotFoundRoute() {
  return (
    <Stack spacing={2} sx={{ alignItems: 'flex-start' }}>
      <Typography variant="h5" component="h2">
        Page not found
      </Typography>
      <Button variant="contained" component={Link} to="/">
        Back to search
      </Button>
    </Stack>
  )
}
