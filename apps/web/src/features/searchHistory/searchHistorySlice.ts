import { createSlice, type PayloadAction } from '@reduxjs/toolkit'

export interface SearchEntry {
  id: string
  query: string
  // Set when the user picked a suggestion; empty when they pressed Enter on free text.
  placeId?: string
  placeName?: string
  searchedAt: string // ISO string: Redux state must be serialisable, so no Date objects
}

export interface SearchHistoryState {
  items: SearchEntry[] // newest first
}

const initialState: SearchHistoryState = { items: [] }

const searchHistorySlice = createSlice({
  name: 'searchHistory',
  initialState,
  reducers: {
    searchRecorded: {
      reducer(state, action: PayloadAction<SearchEntry>) {
        state.items.unshift(action.payload)
      },
      // Reducers must be pure, so the random id and the time are made here, when the action is created.
      prepare(search: { query: string; placeId?: string; placeName?: string }) {
        return {
          payload: { ...search, id: crypto.randomUUID(), searchedAt: new Date().toISOString() },
        }
      },
    },
    historyCleared(state) {
      state.items = []
    },
  },
  selectors: {
    selectSearchHistory: (state) => state.items,
  },
})

export const { searchRecorded, historyCleared } = searchHistorySlice.actions
export const { selectSearchHistory } = searchHistorySlice.selectors
export default searchHistorySlice.reducer
