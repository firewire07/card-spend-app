import BookmarkAddIcon from '@mui/icons-material/BookmarkAdd'
import BookmarkAddedIcon from '@mui/icons-material/BookmarkAdded'
import Button from '@mui/material/Button'
import Stack from '@mui/material/Stack'

import { ApiErrorAlert } from '@/components/api-error-alert'
import { useSaveMerchantMutation } from '@/features/merchants/api/merchants-api'
import type { NewMerchant } from '@/features/merchants/types'

interface SaveMerchantButtonProps {
  merchant: NewMerchant
}

export function SaveMerchantButton({ merchant }: SaveMerchantButtonProps) {
  const [saveMerchant, { isLoading, isSuccess, error }] = useSaveMerchantMutation()
  const alreadySaved = error?.code === 'DUPLICATE_MERCHANT'

  if (isSuccess || alreadySaved) {
    return (
      <Button size="small" startIcon={<BookmarkAddedIcon />} disabled sx={{ alignSelf: 'flex-start' }}>
        {isSuccess ? 'Saved' : 'Already saved'}
      </Button>
    )
  }

  return (
    <Stack spacing={1} sx={{ alignItems: 'flex-start' }}>
      <Button
        variant="contained"
        size="small"
        startIcon={<BookmarkAddIcon />}
        loading={isLoading}
        onClick={() => saveMerchant(merchant)}
      >
        Save merchant
      </Button>
      {error && <ApiErrorAlert error={error} action="save this merchant" />}
    </Stack>
  )
}
