import { createAction, createSlice, type PayloadAction } from '@reduxjs/toolkit'

import { fetchSuggestions, MIN_QUERY_LENGTH, selectPlace } from '@/features/places/stores/places-thunks'
import type { PlaceDetails, PlaceSuggestion } from '@/features/places/types'

type Status = 'idle' | 'loading' | 'succeeded' | 'failed'

export interface PlacesState {
  query: string
  suggestions: PlaceSuggestion[]
  suggestionsStatus: Status
  latestSuggestionsRequestId: string | null
  selectedPlace: PlaceDetails | null
  selectionStatus: Status
  latestSelectionRequestId: string | null
  error: string | null
}

const initialState: PlacesState = {
  query: '',
  suggestions: [],
  suggestionsStatus: 'idle',
  latestSuggestionsRequestId: null,
  selectedPlace: null,
  selectionStatus: 'idle',
  latestSelectionRequestId: null,
  error: null,
}

export const searchSubmitted = createAction<string>('places/searchSubmitted')

const placesSlice = createSlice({
  name: 'places',
  initialState,
  reducers: {
    queryChanged(state, action: PayloadAction<string>) {
      state.query = action.payload
      if (action.payload.trim().length < MIN_QUERY_LENGTH) {
        state.suggestions = []
        state.suggestionsStatus = 'idle'
        state.latestSuggestionsRequestId = null
      }
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(fetchSuggestions.pending, (state, action) => {
        state.suggestionsStatus = 'loading'
        state.latestSuggestionsRequestId = action.meta.requestId
      })
      .addCase(fetchSuggestions.fulfilled, (state, action) => {
        // A slower, older request must not overwrite the answer for what the user typed last.
        if (action.meta.requestId !== state.latestSuggestionsRequestId) {
          return
        }
        state.suggestions = action.payload
        state.suggestionsStatus = 'succeeded'
        state.error = null
      })
      .addCase(fetchSuggestions.rejected, (state, action) => {
        if (action.meta.requestId !== state.latestSuggestionsRequestId) {
          return
        }
        state.suggestions = []
        state.suggestionsStatus = 'failed'
        state.error = action.payload ?? 'Could not load suggestions'
      })
      .addCase(selectPlace.pending, (state, action) => {
        state.selectionStatus = 'loading'
        state.latestSelectionRequestId = action.meta.requestId
        state.suggestions = []
        state.latestSuggestionsRequestId = null
      })
      .addCase(selectPlace.fulfilled, (state, action) => {
        if (action.meta.requestId !== state.latestSelectionRequestId) {
          return
        }
        state.selectedPlace = action.payload
        state.selectionStatus = 'succeeded'
        state.query = action.payload.name
        state.error = null
      })
      .addCase(selectPlace.rejected, (state, action) => {
        if (action.meta.requestId !== state.latestSelectionRequestId) {
          return
        }
        state.selectionStatus = 'failed'
        state.error = action.payload ?? 'Could not load the place'
      })
  },
  selectors: {
    selectQuery: (state) => state.query,
    selectSuggestions: (state) => state.suggestions,
    selectSuggestionsStatus: (state) => state.suggestionsStatus,
    selectSelectedPlace: (state) => state.selectedPlace,
    selectSelectionStatus: (state) => state.selectionStatus,
    selectPlacesError: (state) => state.error,
  },
})

export const { queryChanged } = placesSlice.actions
export const {
  selectQuery,
  selectSuggestions,
  selectSuggestionsStatus,
  selectSelectedPlace,
  selectSelectionStatus,
  selectPlacesError,
} = placesSlice.selectors
export default placesSlice.reducer
