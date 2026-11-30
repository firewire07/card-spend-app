import { isAnyOf } from '@reduxjs/toolkit'

import type { SearchEntry } from '@/features/search-history/types'
import { startAppListening } from '@/lib/listener-middleware'
import { historyCleared, searchRecorded } from './search-history-slice'

const STORAGE_KEY = 'card-spend.search-history'

export function loadSearchHistory(): SearchEntry[] {
  try {
    const stored: unknown = JSON.parse(localStorage.getItem(STORAGE_KEY) ?? '[]')
    return Array.isArray(stored) ? (stored as SearchEntry[]) : []
  } catch {
    return [] // corrupt or blocked storage must not stop the app from starting
  }
}

export function persistSearchHistory() {
  startAppListening({
    matcher: isAnyOf(searchRecorded, historyCleared),
    effect: (_action, listenerApi) => {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(listenerApi.getState().searchHistory.items))
    },
  })
}
