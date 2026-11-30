import Alert from '@mui/material/Alert'
import Paper from '@mui/material/Paper'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'
import { APIProvider } from '@vis.gl/react-google-maps'

import { env } from '@/config/env'
import { PlaceDetails } from '@/features/places/components/place-details'
import { PlaceMap } from '@/features/places/components/place-map'
import { SearchBox } from '@/features/places/components/search-box'
import { queryChanged } from '@/features/places/stores/places-slice'
import { fetchSuggestions, selectPlace } from '@/features/places/stores/places-thunks'
import { SearchHistoryList } from '@/features/search-history/components/search-history-list'
import type { SearchEntry } from '@/features/search-history/types'
import { useAppDispatch } from '@/hooks/redux'
import { GOOGLE_MAPS_REGION } from '@/lib/google-maps'

export function HomeRoute() {
  const dispatch = useAppDispatch()

  function rerunSearch(entry: SearchEntry) {
    if (entry.placeId) {
      dispatch(selectPlace({ placeId: entry.placeId, query: entry.query }))
    } else {
      dispatch(queryChanged(entry.query))
      dispatch(fetchSuggestions(entry.query))
    }
  }

  return (
    <Stack direction={{ xs: 'column', md: 'row' }} spacing={3} sx={{ alignItems: 'flex-start' }}>
      <Paper sx={{ p: 2, flex: 2, width: '100%' }}>
        <Typography variant="subtitle1" component="h2" gutterBottom>
          Find a merchant
        </Typography>
        {env.googleMapsApiKey ? (
          <APIProvider apiKey={env.googleMapsApiKey} region={GOOGLE_MAPS_REGION}>
            <Stack spacing={2}>
              <SearchBox />
              <PlaceDetails />
              <PlaceMap />
            </Stack>
          </APIProvider>
        ) : (
          <Alert severity="warning">
            Set VITE_GOOGLE_MAPS_API_KEY in the root .env file, then restart the dev server.
          </Alert>
        )}
      </Paper>
      <Paper sx={{ p: 2, flex: 1, width: '100%' }}>
        <SearchHistoryList onSelect={rerunSearch} />
      </Paper>
    </Stack>
  )
}
