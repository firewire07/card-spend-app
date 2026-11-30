import Alert from '@mui/material/Alert'
import Chip from '@mui/material/Chip'
import LinearProgress from '@mui/material/LinearProgress'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'
import type { ReactNode } from 'react'

import { selectSelectedPlace, selectSelectionStatus } from '@/features/places/stores/places-slice'
import { useAppSelector } from '@/hooks/redux'

interface PlaceDetailsProps {
  action?: ReactNode
}

export function PlaceDetails({ action }: PlaceDetailsProps) {
  const place = useAppSelector(selectSelectedPlace)
  const status = useAppSelector(selectSelectionStatus)

  if (status === 'loading') {
    return <LinearProgress aria-label="Loading place details" />
  }
  if (!place) {
    return (
      <Typography variant="body2" color="text.secondary">
        Pick a suggestion to see the place on the map.
      </Typography>
    )
  }
  return (
    <Stack spacing={1}>
      <Stack direction="row" spacing={1} sx={{ alignItems: 'center' }}>
        <Typography variant="h6" component="h3">
          {place.name}
        </Typography>
        {place.primaryTypeLabel && <Chip size="small" label={place.primaryTypeLabel} />}
      </Stack>
      {place.address && (
        <Typography variant="body2" color="text.secondary">
          {place.address}
        </Typography>
      )}
      {action}
      {status === 'failed' && <Alert severity="warning">Showing the last place that loaded.</Alert>}
    </Stack>
  )
}
