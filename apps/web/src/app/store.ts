import { combineReducers, configureStore } from '@reduxjs/toolkit'
import { setupListeners } from '@reduxjs/toolkit/query'

import { createGooglePlacesClient } from '@/features/places/api/places-client'
import placesReducer from '@/features/places/stores/places-slice'
import {
  loadSearchHistory,
  persistSearchHistory,
} from '@/features/search-history/stores/search-history-persistence'
import searchHistoryReducer from '@/features/search-history/stores/search-history-slice'
import { baseApi } from '@/lib/base-api'
import { listenerMiddleware } from '@/lib/listener-middleware'
import { recordSearchesInHistory } from './listeners'
import authReducer from '@/lib/auth-slice'

const rootReducer = combineReducers({
  auth: authReducer,
  places: placesReducer,
  searchHistory: searchHistoryReducer,
  [baseApi.reducerPath]: baseApi.reducer, // RTK Query cache
})

export const store = configureStore({
  reducer: rootReducer,
  preloadedState: {
    searchHistory: { items: loadSearchHistory() },
  },
  middleware: (getDefaultMiddleware) =>
    getDefaultMiddleware({
      thunk: { extraArgument: { placesClient: createGooglePlacesClient() } },
    })
      .prepend(listenerMiddleware.middleware)
      .concat(baseApi.middleware),
})

persistSearchHistory()
recordSearchesInHistory()
setupListeners(store.dispatch)

export type RootState = ReturnType<typeof rootReducer>
export type AppDispatch = typeof store.dispatch
