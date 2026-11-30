import Box from '@mui/material/Box'
import { AdvancedMarker, Map, useMap } from '@vis.gl/react-google-maps'
import { useEffect } from 'react'

import { env } from '@/config/env'
import { selectSelectedPlace } from '@/features/places/stores/places-slice'
import { useAppSelector } from '@/hooks/redux'

const KUALA_LUMPUR = { lat: 3.139, lng: 101.6869 }

export function PlaceMap() {
  const place = useAppSelector(selectSelectedPlace)

  return (
    <Box sx={{ height: 380, borderRadius: 1, overflow: 'hidden' }}>
      <Map
        defaultCenter={KUALA_LUMPUR}
        defaultZoom={12}
        mapId={env.googleMapId}
        gestureHandling="cooperative"
        streetViewControl={false}
        mapTypeControl={false}
      >
        {place && <AdvancedMarker position={place.location} title={place.name} />}
        <PanToPlace location={place?.location} />
      </Map>
    </Box>
  )
}

function PanToPlace({ location }: { location?: google.maps.LatLngLiteral }) {
  const map = useMap()

  useEffect(() => {
    if (map && location) {
      map.panTo(location)
      map.setZoom(16)
    }
  }, [map, location])

  return null
}
