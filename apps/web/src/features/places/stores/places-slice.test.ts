import { configureStore } from '@reduxjs/toolkit'
import { describe, expect, it, vi } from 'vitest'

import type { PlacesClient } from '@/features/places/api/places-client'
import placesReducer, { queryChanged } from '@/features/places/stores/places-slice'
import { fetchSuggestions, selectPlace } from '@/features/places/stores/places-thunks'
import type { PlaceDetails, PlaceSuggestion } from '@/features/places/types'

function deferred<T>() {
  let resolve!: (value: T) => void
  let reject!: (reason: unknown) => void
  const promise = new Promise<T>((res, rej) => {
    resolve = res
    reject = rej
  })
  return { promise, resolve, reject }
}

function suggestion(text: string): PlaceSuggestion {
  return { placeId: `id-${text}`, primaryText: text, secondaryText: 'Kuala Lumpur' }
}

function details(placeId: string, name: string): PlaceDetails {
  return {
    placeId,
    name,
    address: 'Jalan Ampang',
    location: { lat: 3.15, lng: 101.71 },
    primaryType: 'cafe',
    primaryTypeLabel: 'Cafe',
  }
}

function setup(placesClient: PlacesClient) {
  return configureStore({
    reducer: { places: placesReducer },
    middleware: (getDefaultMiddleware) => getDefaultMiddleware({ thunk: { extraArgument: { placesClient } } }),
  })
}

describe('places suggestions', () => {
  it('keeps the answer for the latest input when an older request finishes last', async () => {
    const older = deferred<PlaceSuggestion[]>()
    const newer = deferred<PlaceSuggestion[]>()
    const client: PlacesClient = {
      suggest: vi.fn().mockReturnValueOnce(older.promise).mockReturnValueOnce(newer.promise),
      getDetails: vi.fn(),
    }
    const store = setup(client)

    const first = store.dispatch(fetchSuggestions('sta'))
    const second = store.dispatch(fetchSuggestions('starbucks'))
    newer.resolve([suggestion('Starbucks KLCC')])
    await second
    older.resolve([suggestion('Station 1')])
    await first

    expect(store.getState().places.suggestions.map((s) => s.primaryText)).toEqual(['Starbucks KLCC'])
    expect(store.getState().places.suggestionsStatus).toBe('succeeded')
  })

  it('does not call Google for fewer than 2 letters', async () => {
    const client: PlacesClient = { suggest: vi.fn(), getDetails: vi.fn() }
    const store = setup(client)

    await store.dispatch(fetchSuggestions(' s '))

    expect(client.suggest).not.toHaveBeenCalled()
    expect(store.getState().places.suggestionsStatus).toBe('idle')
  })

  it('drops an in-flight answer once the input is cleared', async () => {
    const pending = deferred<PlaceSuggestion[]>()
    const client: PlacesClient = { suggest: vi.fn().mockReturnValue(pending.promise), getDetails: vi.fn() }
    const store = setup(client)

    const request = store.dispatch(fetchSuggestions('kopi'))
    store.dispatch(queryChanged(''))
    pending.resolve([suggestion('Kopi Tiam')])
    await request

    expect(store.getState().places.suggestions).toEqual([])
  })

  it('stores the error message when Google fails', async () => {
    const client: PlacesClient = {
      suggest: vi.fn().mockRejectedValue(new Error('This API key is not authorized')),
      getDetails: vi.fn(),
    }
    const store = setup(client)

    await store.dispatch(fetchSuggestions('kopi'))

    expect(store.getState().places.suggestionsStatus).toBe('failed')
    expect(store.getState().places.error).toBe('This API key is not authorized')
  })
})

describe('places selection', () => {
  it('stores the picked place and shows its name in the input', async () => {
    const client: PlacesClient = {
      suggest: vi.fn().mockResolvedValue([suggestion('Starbucks KLCC')]),
      getDetails: vi.fn().mockResolvedValue(details('p-1', 'Starbucks KLCC')),
    }
    const store = setup(client)
    await store.dispatch(fetchSuggestions('starb'))

    await store.dispatch(selectPlace({ placeId: 'p-1', query: 'starb' }))

    const state = store.getState().places
    expect(state.selectedPlace?.name).toBe('Starbucks KLCC')
    expect(state.query).toBe('Starbucks KLCC')
    expect(state.suggestions).toEqual([])
    expect(client.getDetails).toHaveBeenCalledWith('p-1')
  })

  it('keeps the most recent pick when an older details call finishes last', async () => {
    const older = deferred<PlaceDetails>()
    const newer = deferred<PlaceDetails>()
    const client: PlacesClient = {
      suggest: vi.fn(),
      getDetails: vi.fn().mockReturnValueOnce(older.promise).mockReturnValueOnce(newer.promise),
    }
    const store = setup(client)

    const first = store.dispatch(selectPlace({ placeId: 'p-1', query: 'a' }))
    const second = store.dispatch(selectPlace({ placeId: 'p-2', query: 'b' }))
    newer.resolve(details('p-2', 'Second'))
    await second
    older.resolve(details('p-1', 'First'))
    await first

    expect(store.getState().places.selectedPlace?.placeId).toBe('p-2')
  })
})
