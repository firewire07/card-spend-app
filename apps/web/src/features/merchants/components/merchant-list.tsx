import Alert from '@mui/material/Alert'
import Chip from '@mui/material/Chip'
import CircularProgress from '@mui/material/CircularProgress'
import List from '@mui/material/List'
import ListItem from '@mui/material/ListItem'
import ListItemText from '@mui/material/ListItemText'
import Pagination from '@mui/material/Pagination'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'
import { useState } from 'react'

import { useGetMerchantsQuery } from '@/features/merchants/api/merchants-api'
import type { MerchantCategory } from '@/features/merchants/types'

const PAGE_SIZE = 10

const categoryLabels: Record<MerchantCategory, string> = {
  FOOD: 'Food & drink',
  FUEL: 'Fuel',
  ATM: 'ATM & bank',
  RETAIL: 'Retail',
  OTHER: 'Other',
}

const savedAt = new Intl.DateTimeFormat(undefined, { dateStyle: 'medium' })

export function MerchantList() {
  const [page, setPage] = useState(0)
  const { data, error, isLoading, isFetching } = useGetMerchantsQuery({ page, size: PAGE_SIZE })

  if (isLoading) {
    return (
      <Stack sx={{ alignItems: 'center', py: 4 }}>
        <CircularProgress aria-label="Loading saved merchants" />
      </Stack>
    )
  }

  if (error) {
    return (
      <Alert severity="error">
        Could not load saved merchants: {error.message ?? 'unknown error'}
        {'correlationId' in error && error.correlationId ? ` (reference ${error.correlationId})` : ''}
      </Alert>
    )
  }

  if (!data || data.totalElements === 0) {
    return (
      <Typography variant="body2" color="text.secondary" sx={{ py: 2 }}>
        No saved merchants yet. Search for a place and save it.
      </Typography>
    )
  }

  return (
    <Stack spacing={2}>
      <List dense sx={{ opacity: isFetching ? 0.5 : 1, transition: 'opacity 150ms' }}>
        {data.content.map((merchant) => (
          <ListItem
            key={merchant.id}
            disableGutters
            secondaryAction={<Chip size="small" variant="outlined" label={categoryLabels[merchant.category]} />}
          >
            <ListItemText
              primary={merchant.name}
              secondary={[merchant.address, `saved ${savedAt.format(new Date(merchant.createdAt))}`]
                .filter(Boolean)
                .join(' · ')}
            />
          </ListItem>
        ))}
      </List>
      {data.totalPages > 1 && (
        <Pagination
          count={data.totalPages}
          page={page + 1} // MUI counts from 1, Spring from 0
          onChange={(_event, value) => setPage(value - 1)}
          sx={{ alignSelf: 'center' }}
        />
      )}
    </Stack>
  )
}
