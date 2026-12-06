import { searchSubmitted } from '@/features/places/stores/places-slice'
import { selectPlace } from '@/features/places/stores/places-thunks'
import { searchRecorded } from '@/features/search-history/stores/search-history-slice'
import { startAppListening } from '@/lib/listener-middleware'

// Wire these listeners to the Redux store.
export function recordSearchesInHistory() {
  startAppListening({
    actionCreator: searchSubmitted,
    effect: (action, listenerApi) => {
      listenerApi.dispatch(searchRecorded({ query: action.payload }))
    },
  })
  startAppListening({
    actionCreator: selectPlace.fulfilled,
    effect: (action, listenerApi) => {
      const { placeId, name } = action.payload
      listenerApi.dispatch(searchRecorded({ query: action.meta.arg.query, placeId, placeName: name }))
    },
  })
}
