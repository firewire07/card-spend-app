import type { PlaceDetails, PlaceSuggestion } from '@/features/places/types'
import { loadPlacesLibrary } from '@/lib/google-maps'

export interface PlacesClient {
  suggest(input: string): Promise<PlaceSuggestion[]>
  getDetails(placeId: string): Promise<PlaceDetails>
}

const DETAIL_FIELDS = ['displayName', 'formattedAddress', 'location', 'primaryType', 'primaryTypeDisplayName']

/**
 * Reference:
 * - https://developers.google.com/maps/documentation/javascript/place-autocomplete-data
 * - https://developers.google.com/maps/documentation/javascript/place-details
 */
export function createGooglePlacesClient(): PlacesClient {
  // Neither is serialisable, so they stay here and never go into Redux.
  let sessionToken: google.maps.places.AutocompleteSessionToken | null = null
  let predictions = new Map<string, google.maps.places.PlacePrediction>()

  return {
    async suggest(input) {
      const { AutocompleteSessionToken, AutocompleteSuggestion } = await loadPlacesLibrary()
      sessionToken ??= new AutocompleteSessionToken()

      const { suggestions } = await AutocompleteSuggestion.fetchAutocompleteSuggestions({
        input,
        sessionToken,
        includedRegionCodes: ['my'],
      })

      predictions = new Map()
      return suggestions.flatMap(({ placePrediction }) => {
        if (!placePrediction) {
          return []
        }
        predictions.set(placePrediction.placeId, placePrediction)
        return [
          {
            placeId: placePrediction.placeId,
            primaryText: (placePrediction.mainText ?? placePrediction.text).toString(),
            secondaryText: placePrediction.secondaryText?.toString() ?? null,
          },
        ]
      })
    },

    async getDetails(placeId) {
      const { Place } = await loadPlacesLibrary()
      // toPlace() carries the session token, so the suggestions and this details call are billed as one session.
      const place = predictions.get(placeId)?.toPlace() ?? new Place({ id: placeId })
      sessionToken = null
      predictions = new Map()

      await place.fetchFields({ fields: DETAIL_FIELDS })
      if (!place.location) {
        throw new Error('Google returned no location for this place')
      }
      return {
        placeId: place.id,
        name: place.displayName ?? 'Unnamed place',
        address: place.formattedAddress ?? null,
        location: { lat: place.location.lat(), lng: place.location.lng() },
        primaryType: place.primaryType ?? null,
        primaryTypeLabel: place.primaryTypeDisplayName ?? null,
      }
    },
  }
}
