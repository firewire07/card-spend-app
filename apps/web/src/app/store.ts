import { combineReducers, configureStore } from '@reduxjs/toolkit'
import { setupListeners } from '@reduxjs/toolkit/query'

import {
  loadSearchHistory,
  persistSearchHistory,
} from '@/features/search-history/stores/search-history-persistence'
import searchHistoryReducer from '@/features/search-history/stores/search-history-slice'
import { baseApi } from '@/lib/base-api'
import { listenerMiddleware } from '@/lib/listener-middleware'

// The app layer is the only place that knows every feature: it combines their reducers into one store.
const rootReducer = combineReducers({
  searchHistory: searchHistoryReducer,
  [baseApi.reducerPath]: baseApi.reducer, // RTK Query cache for our API
})

export const store = configureStore({
  reducer: rootReducer,
  preloadedState: {
    searchHistory: { items: loadSearchHistory() },
  },
  middleware: (getDefaultMiddleware) =>
    getDefaultMiddleware().prepend(listenerMiddleware.middleware).concat(baseApi.middleware),
})

persistSearchHistory()
// Lets queries opt in to refetching when the tab regains focus or the network comes back.
setupListeners(store.dispatch)

export type RootState = ReturnType<typeof rootReducer>
export type AppDispatch = typeof store.dispatch
