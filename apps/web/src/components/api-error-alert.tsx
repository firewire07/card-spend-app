import Alert from '@mui/material/Alert'
import type { SerializedError } from '@reduxjs/toolkit'

import type { ApiError } from '@/types/api'

interface ApiErrorAlertProps {
  error: ApiError | SerializedError
  action: string
}

export function ApiErrorAlert({ error, action }: ApiErrorAlertProps) {
  const reference = 'correlationId' in error ? error.correlationId : undefined

  return (
    <Alert severity="error">
      Could not {action}: {error.message ?? 'unknown error'}
      {reference && ` (reference ${reference})`}
    </Alert>
  )
}
