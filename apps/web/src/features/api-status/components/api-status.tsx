import Chip from '@mui/material/Chip'

import { useGetSavedMerchantCountQuery } from '@/features/api-status/api/api-status-api'

export function ApiStatus() {
  const { data: merchants, isLoading, isError } = useGetSavedMerchantCountQuery(undefined, {
    refetchOnFocus: true,
    refetchOnReconnect: true,
  })

  if (isLoading) {
    return <Chip size="small" label="Checking API…" />
  }
  if (isError) {
    return <Chip size="small" color="error" label="API not reachable" />
  }
  return <Chip size="small" color="success" label={`API connected · ${merchants} saved merchants`} />
}
