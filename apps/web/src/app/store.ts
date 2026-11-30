import { combineReducers, configureStore } from '@reduxjs/toolkit'

import searchHistoryReducer from '../features/searchHistory/searchHistorySlice'
import { loadSearchHistory, persistSearchHistory } from '../features/searchHistory/searchHistoryStorage'
import { listenerMiddleware } from './listenerMiddleware'

const rootReducer = combineReducers({
  searchHistory: searchHistoryReducer,
})

export const store = configureStore({
  reducer: rootReducer,
  preloadedState: {
    searchHistory: { items: loadSearchHistory() },
  },
  middleware: (getDefaultMiddleware) => getDefaultMiddleware().prepend(listenerMiddleware.middleware),
})

persistSearchHistory()

export type RootState = ReturnType<typeof rootReducer>
export type AppDispatch = typeof store.dispatch
