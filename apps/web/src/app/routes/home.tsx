import Paper from '@mui/material/Paper'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'

import { SearchBox } from '@/features/places/components/search-box'
import { SearchHistoryList } from '@/features/search-history/components/search-history-list'
import { searchRecorded } from '@/features/search-history/stores/search-history-slice'
import { useAppDispatch } from '@/hooks/redux'

// Features never import each other; this page composes them. The search box reports a search,
// and the page decides that it goes into the history.
export function HomeRoute() {
  const dispatch = useAppDispatch()

  return (
    <Stack direction={{ xs: 'column', md: 'row' }} spacing={3} sx={{ alignItems: 'flex-start' }}>
      <Paper sx={{ p: 2, flex: 2, width: '100%' }}>
        <Typography variant="subtitle1" component="h2" gutterBottom>
          Find a merchant
        </Typography>
        <SearchBox onSearch={(query) => dispatch(searchRecorded({ query }))} />
      </Paper>
      <Paper sx={{ p: 2, flex: 1, width: '100%' }}>
        <SearchHistoryList />
      </Paper>
    </Stack>
  )
}
