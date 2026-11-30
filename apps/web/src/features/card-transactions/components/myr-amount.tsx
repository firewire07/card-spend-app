import Skeleton from '@mui/material/Skeleton'
import Tooltip from '@mui/material/Tooltip'
import Typography from '@mui/material/Typography'

import { useGetConversionQuery } from '@/features/card-transactions/api/card-transactions-api'
import { formatAmount, formatDate } from '@/features/card-transactions/utils/format'

interface MyrAmountProps {
  transactionId: string
}

export function MyrAmount({ transactionId }: MyrAmountProps) {
  const { currentData: conversion, error } = useGetConversionQuery({ id: transactionId, to: 'MYR' })

  if (error) {
    return (
      <Tooltip title={error.message ?? 'The exchange rate service did not answer'}>
        <Typography variant="caption" color="warning.main">
          MYR rate unavailable
        </Typography>
      </Tooltip>
    )
  }
  if (!conversion) {
    return <Skeleton width={72} sx={{ display: 'inline-block' }} />
  }
  return (
    <Tooltip title={`1 ${conversion.currency} = ${conversion.rate} MYR, rate of ${formatDate(conversion.rateDate)}`}>
      <Typography variant="caption" color="text.secondary">
        ≈ {formatAmount(conversion.convertedAmount, 'MYR')}
      </Typography>
    </Tooltip>
  )
}
