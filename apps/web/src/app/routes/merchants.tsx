import Paper from '@mui/material/Paper'
import Typography from '@mui/material/Typography'

import { MerchantList } from '@/features/merchants/components/merchant-list'

export function MerchantsRoute() {
  return (
    <Paper sx={{ p: 2 }}>
      <Typography variant="subtitle1" component="h2" gutterBottom>
        Saved merchants
      </Typography>
      <MerchantList />
    </Paper>
  )
}
