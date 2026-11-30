export interface PlaceSuggestion {
  placeId: string
  primaryText: string
  secondaryText: string | null
}

export interface PlaceDetails {
  placeId: string
  name: string
  address: string | null
  location: { lat: number; lng: number }
  primaryType: string | null
  primaryTypeLabel: string | null
}
