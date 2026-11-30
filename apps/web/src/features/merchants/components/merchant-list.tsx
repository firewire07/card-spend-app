import Chip from '@mui/material/Chip'
import CircularProgress from '@mui/material/CircularProgress'
import List from '@mui/material/List'
import ListItem from '@mui/material/ListItem'
import ListItemButton from '@mui/material/ListItemButton'
import ListItemText from '@mui/material/ListItemText'
import Pagination from '@mui/material/Pagination'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'
import { useState } from 'react'

import { ApiErrorAlert } from '@/components/api-error-alert'
import { useGetMerchantsQuery } from '@/features/merchants/api/merchants-api'
import { categoryLabels } from '@/features/merchants/utils/category-labels'

const PAGE_SIZE = 10

const savedAt = new Intl.DateTimeFormat(undefined, { dateStyle: 'medium' })

interface MerchantListProps {
  selectedId?: string
  onSelect: (merchantId: string) => void
}

export function MerchantList({ selectedId, onSelect }: MerchantListProps) {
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
    return <ApiErrorAlert error={error} action="load saved merchants" />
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
          <ListItem key={merchant.id} disablePadding>
            <ListItemButton
              selected={merchant.id === selectedId}
              onClick={() => onSelect(merchant.id)}
              sx={{ borderRadius: 1, gap: 1 }}
            >
              <ListItemText
                primary={merchant.name}
                secondary={[merchant.address, `saved ${savedAt.format(new Date(merchant.createdAt))}`]
                  .filter(Boolean)
                  .join(' · ')}
              />
              <Chip
                size="small"
                variant="outlined"
                label={categoryLabels[merchant.category]}
                sx={{ flexShrink: 0 }}
              />
            </ListItemButton>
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
