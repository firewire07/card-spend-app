import { createSlice, type PayloadAction } from '@reduxjs/toolkit'

import type { NewSearch, SearchEntry } from '@/features/search-history/types'

export interface SearchHistoryState {
  items: SearchEntry[] // newest first
}

const MAX_ITEMS = 20

const initialState: SearchHistoryState = { items: [] }

function isSameSearch(a: NewSearch, b: NewSearch) {
  if (a.placeId || b.placeId) {
    return a.placeId === b.placeId
  }
  return a.query.toLowerCase() === b.query.toLowerCase()
}

const searchHistorySlice = createSlice({
  name: 'searchHistory',
  initialState,
  reducers: {
    searchRecorded: {
      reducer(state, action: PayloadAction<SearchEntry>) {
        // A repeated search moves to the top instead of appearing twice.
        const others = state.items.filter((item) => !isSameSearch(item, action.payload))
        state.items = [action.payload, ...others].slice(0, MAX_ITEMS)
      },
      // Reducers must be pure, so the random id and the time are made here, when the action is created.
      prepare(search: NewSearch) {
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
