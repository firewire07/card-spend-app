import SearchIcon from '@mui/icons-material/Search'
import InputAdornment from '@mui/material/InputAdornment'
import TextField from '@mui/material/TextField'
import { useState, type KeyboardEvent } from 'react'

import { useAppDispatch } from '../../app/hooks'
import { searchRecorded } from '../searchHistory/searchHistorySlice'

// B2 turns this into an Autocomplete with Google suggestions; Enter on free text still records a search.
export function SearchBox() {
  const dispatch = useAppDispatch()
  const [query, setQuery] = useState('')

  function handleKeyDown(event: KeyboardEvent<HTMLInputElement>) {
    const trimmed = query.trim()
    if (event.key === 'Enter' && trimmed) {
      dispatch(searchRecorded({ query: trimmed }))
      setQuery('')
    }
  }

  return (
    <TextField
      fullWidth
      label="Search shops, cafes, ATMs"
      value={query}
      onChange={(event) => setQuery(event.target.value)}
      onKeyDown={handleKeyDown}
      slotProps={{
        input: {
          startAdornment: (
            <InputAdornment position="start">
              <SearchIcon />
            </InputAdornment>
          ),
        },
      }}
    />
  )
}
