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
})
