export interface SearchEntry {
  id: string
  query: string
  placeId?: string
  placeName?: string
  searchedAt: string // ISO string: Redux state must be serialisable, so no Date objects
}

export type NewSearch = Pick<SearchEntry, 'query' | 'placeId' | 'placeName'>
