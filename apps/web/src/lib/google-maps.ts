import { setOptions } from '@googlemaps/js-api-loader'

import { env } from '@/config/env'

export const GOOGLE_MAPS_REGION = 'MY'

// The map's APIProvider may already have installed google.maps.importLibrary; reuse it so the script loads once.
export async function loadPlacesLibrary(): Promise<google.maps.PlacesLibrary> {
  if (!window.google?.maps?.importLibrary) {
    setOptions({ key: env.googleMapsApiKey, v: 'weekly', region: GOOGLE_MAPS_REGION })
  }
  return (await google.maps.importLibrary('places')) as google.maps.PlacesLibrary
}
