import Button from '@mui/material/Button'
import Paper from '@mui/material/Paper'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'
import { skipToken } from '@reduxjs/toolkit/query'
import { Link as RouterLink, useNavigate, useParams } from 'react-router'

import { RecentTransactions } from '@/features/card-transactions/components/recent-transactions'
import { SimulatePaymentButton } from '@/features/card-transactions/components/simulate-payment-button'
import { useGetMerchantQuery } from '@/features/merchants/api/merchants-api'
import { MerchantDetails } from '@/features/merchants/components/merchant-details'
import { MerchantList } from '@/features/merchants/components/merchant-list'

export function MerchantsRoute() {
  const { merchantId } = useParams()
  const navigate = useNavigate()
  const { currentData: merchant } = useGetMerchantQuery(merchantId ?? skipToken)

  return (
    <Stack direction={{ xs: 'column', md: 'row' }} spacing={3} sx={{ alignItems: 'flex-start' }}>
      <Paper sx={{ p: 2, flex: 1, width: '100%' }}>
        <Typography variant="subtitle1" component="h2" gutterBottom>
          Saved merchants
        </Typography>
        <MerchantList selectedId={merchantId} onSelect={(id) => navigate(`/merchants/${id}`)} />
      </Paper>
      <Paper sx={{ p: 2, flex: 1, width: '100%' }}>
        {merchantId ? (
          <MerchantDetails merchantId={merchantId}>
            <RecentTransactions merchantId={merchantId} />
            {merchant && (
              <Stack direction="row" spacing={1}>
                <SimulatePaymentButton merchant={merchant} />
                <Button size="small" component={RouterLink} to={`/transactions?merchantId=${merchant.id}`}>
                  All transactions
                </Button>
              </Stack>
            )}
          </MerchantDetails>
        ) : (
          <Typography variant="body2" color="text.secondary">
            Select a merchant to see its latest card spend.
          </Typography>
        )}
      </Paper>
    </Stack>
  )
}
