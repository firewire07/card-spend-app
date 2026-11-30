import PlaceIcon from '@mui/icons-material/Place'
import SearchIcon from '@mui/icons-material/Search'
import Autocomplete from '@mui/material/Autocomplete'
import CircularProgress from '@mui/material/CircularProgress'
import InputAdornment from '@mui/material/InputAdornment'
import ListItemIcon from '@mui/material/ListItemIcon'
import ListItemText from '@mui/material/ListItemText'
import TextField from '@mui/material/TextField'

import { usePlaceSuggestions } from '@/features/places/hooks/use-place-suggestions'
import {
  queryChanged,
  searchSubmitted,
  selectPlacesError,
  selectQuery,
  selectSuggestions,
  selectSuggestionsStatus,
} from '@/features/places/stores/places-slice'
import { MIN_QUERY_LENGTH, selectPlace } from '@/features/places/stores/places-thunks'
import type { PlaceSuggestion } from '@/features/places/types'
import { useAppDispatch, useAppSelector } from '@/hooks/redux'

export function SearchBox() {
  const dispatch = useAppDispatch()
  const query = useAppSelector(selectQuery)
  const suggestions = useAppSelector(selectSuggestions)
  const status = useAppSelector(selectSuggestionsStatus)
  const error = useAppSelector(selectPlacesError)
  const requestSuggestions = usePlaceSuggestions()

  return (
    <Autocomplete<PlaceSuggestion, false, false, true>
      freeSolo
      options={suggestions}
      filterOptions={(options) => options}
      getOptionLabel={(option) => (typeof option === 'string' ? option : option.primaryText)}
      getOptionKey={(option) => (typeof option === 'string' ? option : option.placeId)}
      inputValue={query}
      onInputChange={(_event, value, reason) => {
        dispatch(queryChanged(value))
        if (reason === 'input') {
          requestSuggestions(value)
        }
      }}
      onChange={(_event, value) => {
        if (typeof value === 'string') {
          const trimmed = value.trim()
          if (trimmed) {
            dispatch(searchSubmitted(trimmed))
          }
        } else if (value) {
          dispatch(selectPlace({ placeId: value.placeId, query }))
        }
      }}
      loading={status === 'loading'}
      noOptionsText={query.trim().length < MIN_QUERY_LENGTH ? 'Type at least 2 letters' : 'No places found'}
      renderOption={({ key, ...props }, option) => (
        <li key={key} {...props}>
          <ListItemIcon sx={{ minWidth: 36 }}>
            <PlaceIcon fontSize="small" />
          </ListItemIcon>
          <ListItemText primary={option.primaryText} secondary={option.secondaryText} />
        </li>
      )}
      renderInput={(params) => (
        <TextField
          {...params}
          label="Search shops, cafes, ATMs"
          error={Boolean(error)}
          helperText={error ?? ' '}
          slotProps={{
            ...params.slotProps,
            input: {
              ...params.slotProps.input,
              startAdornment: (
                <InputAdornment position="start">
                  <SearchIcon />
                </InputAdornment>
              ),
              endAdornment: (
                <>
                  {status === 'loading' && <CircularProgress color="inherit" size={18} />}
                  {params.slotProps.input.endAdornment}
                </>
              ),
            },
          }}
        />
      )}
    />
  )
}
