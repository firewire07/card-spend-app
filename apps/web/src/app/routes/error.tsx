import Alert from '@mui/material/Alert'
import Button from '@mui/material/Button'
import { isRouteErrorResponse, useRouteError } from 'react-router'

// Catches render errors and failed lazy imports (e.g. an old chunk deleted by a new deploy).
export function RouteError() {
  const error = useRouteError()
  const message = isRouteErrorResponse(error)
    ? `${error.status} ${error.statusText}`
    : error instanceof Error
      ? error.message
      : 'Unknown error'

  return (
    <Alert
      severity="error"
      sx={{ m: 3 }}
      action={
        <Button color="inherit" size="small" onClick={() => window.location.reload()}>
          Reload
        </Button>
      }
    >
      Something went wrong: {message}
    </Alert>
  )
}
