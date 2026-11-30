import HistoryIcon from '@mui/icons-material/History'
import PlaceIcon from '@mui/icons-material/Place'
import Button from '@mui/material/Button'
import List from '@mui/material/List'
import ListItem from '@mui/material/ListItem'
import ListItemButton from '@mui/material/ListItemButton'
import ListItemIcon from '@mui/material/ListItemIcon'
import ListItemText from '@mui/material/ListItemText'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'

import { historyCleared, selectSearchHistory } from '@/features/search-history/stores/search-history-slice'
import type { SearchEntry } from '@/features/search-history/types'
import { useAppDispatch, useAppSelector } from '@/hooks/redux'

const timeFormat = new Intl.DateTimeFormat(undefined, { dateStyle: 'medium', timeStyle: 'short' })

interface SearchHistoryListProps {
  onSelect: (entry: SearchEntry) => void
}

export function SearchHistoryList({ onSelect }: SearchHistoryListProps) {
  const dispatch = useAppDispatch()
  const items = useAppSelector(selectSearchHistory)

  return (
    <>
      <Stack direction="row" sx={{ alignItems: 'center', justifyContent: 'space-between' }}>
        <Typography variant="subtitle1" component="h2">
          Your searches
        </Typography>
        <Button size="small" disabled={items.length === 0} onClick={() => dispatch(historyCleared())}>
          Clear
        </Button>
      </Stack>

      {items.length === 0 ? (
        <Typography variant="body2" color="text.secondary" sx={{ py: 2 }}>
          Searches you try show up here.
        </Typography>
      ) : (
        <List dense>
          {items.map((entry) => (
            <ListItem key={entry.id} disablePadding>
              <ListItemButton onClick={() => onSelect(entry)} sx={{ borderRadius: 1 }}>
                <ListItemIcon sx={{ minWidth: 36 }}>{entry.placeId ? <PlaceIcon /> : <HistoryIcon />}</ListItemIcon>
                <ListItemText
                  primary={entry.placeName ?? entry.query}
                  secondary={timeFormat.format(new Date(entry.searchedAt))}
                />
              </ListItemButton>
            </ListItem>
          ))}
        </List>
      )}
    </>
  )
}
