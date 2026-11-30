import Paper from '@mui/material/Paper'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'
import { useNavigate, useParams } from 'react-router'

import { RecentTransactions } from '@/features/card-transactions/components/recent-transactions'
import { MerchantDetails } from '@/features/merchants/components/merchant-details'
import { MerchantList } from '@/features/merchants/components/merchant-list'

export function MerchantsRoute() {
  const { merchantId } = useParams()
  const navigate = useNavigate()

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
