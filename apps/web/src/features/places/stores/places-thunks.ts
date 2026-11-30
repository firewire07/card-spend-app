import { createAsyncThunk } from '@reduxjs/toolkit'

import type { PlacesClient } from '@/features/places/api/places-client'
import type { PlaceDetails, PlaceSuggestion } from '@/features/places/types'

export const MIN_QUERY_LENGTH = 2

interface PlacesThunkConfig {
  extra: { placesClient: PlacesClient }
  rejectValue: string
}

function messageOf(error: unknown) {
  return error instanceof Error ? error.message : 'Google Places is not available'
}

export const fetchSuggestions = createAsyncThunk<PlaceSuggestion[], string, PlacesThunkConfig>(
  'places/fetchSuggestions',
  async (input, { extra, rejectWithValue }) => {
    try {
      return await extra.placesClient.suggest(input.trim())
    } catch (error) {
      return rejectWithValue(messageOf(error))
    }
  },
  { condition: (input) => input.trim().length >= MIN_QUERY_LENGTH },
)

export const selectPlace = createAsyncThunk<PlaceDetails, { placeId: string; query: string }, PlacesThunkConfig>(
  'places/selectPlace',
  async ({ placeId }, { extra, rejectWithValue }) => {
    try {
      return await extra.placesClient.getDetails(placeId)
    } catch (error) {
      return rejectWithValue(messageOf(error))
    }
  },
)
