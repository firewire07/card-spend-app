// The only file that reads import.meta.env; everything else imports from here.
export const env = {
  googleMapsApiKey: import.meta.env.VITE_GOOGLE_MAPS_API_KEY ?? '',
  googleMapId: import.meta.env.VITE_GOOGLE_MAP_ID || 'DEMO_MAP_ID',
}
