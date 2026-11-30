import Chip from '@mui/material/Chip'
import LinearProgress from '@mui/material/LinearProgress'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'
import type { ReactNode } from 'react'

import { ApiErrorAlert } from '@/components/api-error-alert'
import { useGetMerchantQuery } from '@/features/merchants/api/merchants-api'
import { categoryLabels } from '@/features/merchants/utils/category-labels'

interface MerchantDetailsProps {
  merchantId: string
  children?: ReactNode
}

export function MerchantDetails({ merchantId, children }: MerchantDetailsProps) {
  const { currentData: merchant, error } = useGetMerchantQuery(merchantId)

  if (error) {
    return <ApiErrorAlert error={error} action="load this merchant" />
  }
  if (!merchant) {
    return <LinearProgress aria-label="Loading merchant" />
  }

  return (
    <Stack spacing={2}>
      <Stack spacing={0.5}>
        <Stack direction="row" spacing={1} sx={{ alignItems: 'center' }}>
          <Typography variant="h6" component="h3">
            {merchant.name}
          </Typography>
          <Chip size="small" variant="outlined" label={categoryLabels[merchant.category]} />
        </Stack>
        {merchant.address && (
          <Typography variant="body2" color="text.secondary">
            {merchant.address}
          </Typography>
        )}
      </Stack>
      {children}
    </Stack>
  )
}
