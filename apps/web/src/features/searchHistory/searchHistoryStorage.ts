import { isAnyOf } from '@reduxjs/toolkit'

import { startAppListening } from '../../app/listenerMiddleware'
import { historyCleared, searchRecorded, type SearchEntry } from './searchHistorySlice'

const STORAGE_KEY = 'card-spend.search-history'

export function loadSearchHistory(): SearchEntry[] {
  try {
    const stored: unknown = JSON.parse(localStorage.getItem(STORAGE_KEY) ?? '[]')
    return Array.isArray(stored) ? (stored as SearchEntry[]) : []
  } catch {
    return [] // corrupt or blocked storage must not stop the app from starting
  }
}

// Like an NgRx effect that doesn't dispatch: after a history action, write the new list to localStorage.
export function persistSearchHistory() {
  startAppListening({
    matcher: isAnyOf(searchRecorded, historyCleared),
    effect: (_action, listenerApi) => {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(listenerApi.getState().searchHistory.items))
    },
  })
}
