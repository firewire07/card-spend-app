import SearchIcon from '@mui/icons-material/Search'
import InputAdornment from '@mui/material/InputAdornment'
import TextField from '@mui/material/TextField'
import { useState, type KeyboardEvent } from 'react'

interface SearchBoxProps {
  onSearch: (query: string) => void
}

export function SearchBox({ onSearch }: SearchBoxProps) {
  const [query, setQuery] = useState('')

  function handleKeyDown(event: KeyboardEvent<HTMLInputElement>) {
    const trimmed = query.trim()
    if (event.key === 'Enter' && trimmed) {
      onSearch(trimmed)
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
