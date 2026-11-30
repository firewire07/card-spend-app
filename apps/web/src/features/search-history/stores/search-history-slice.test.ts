import { describe, expect, it } from 'vitest'

import reducer, { historyCleared, searchRecorded, type SearchHistoryState } from './search-history-slice'

describe('searchHistory slice', () => {
  it('puts the newest search first, with an id and a time', () => {
    const first = reducer(undefined, searchRecorded({ query: 'kopi' }))
    const second = reducer(first, searchRecorded({ query: 'petrol', placeId: 'p-1', placeName: 'Petrol Station' }))

    expect(second.items.map((entry) => entry.query)).toEqual(['petrol', 'kopi'])
    expect(second.items[0]).toMatchObject({ placeId: 'p-1', placeName: 'Petrol Station' })
    expect(second.items[0].id).not.toEqual(second.items[1].id)
    expect(Date.parse(second.items[0].searchedAt)).not.toBeNaN()
  })

  it('does not change the previous state', () => {
    const before: SearchHistoryState = { items: [] }
    reducer(before, searchRecorded({ query: 'kopi' }))

    expect(before.items).toHaveLength(0)
  })

  it('clears every search', () => {
    const withOne = reducer(undefined, searchRecorded({ query: 'kopi' }))

    expect(reducer(withOne, historyCleared()).items).toEqual([])
  })

  it('moves a repeated search to the top instead of adding it twice', () => {
    let state = reducer(undefined, searchRecorded({ query: 'Kopi' }))
    state = reducer(state, searchRecorded({ query: 'petrol' }))
    state = reducer(state, searchRecorded({ query: 'kopi' }))

    expect(state.items.map((entry) => entry.query)).toEqual(['kopi', 'petrol'])
  })

  it('treats picks of the same place as one search', () => {
    let state = reducer(undefined, searchRecorded({ query: 'starb', placeId: 'p-1', placeName: 'Starbucks' }))
    state = reducer(state, searchRecorded({ query: 'starbucks klcc', placeId: 'p-1', placeName: 'Starbucks' }))

    expect(state.items).toHaveLength(1)
    expect(state.items[0].query).toBe('starbucks klcc')
  })

  it('keeps only the 20 newest searches', () => {
    let state = reducer(undefined, searchRecorded({ query: 'search 0' }))
    for (let i = 1; i < 25; i++) {
      state = reducer(state, searchRecorded({ query: `search ${i}` }))
    }

    expect(state.items).toHaveLength(20)
    expect(state.items[0].query).toBe('search 24')
  })
})
