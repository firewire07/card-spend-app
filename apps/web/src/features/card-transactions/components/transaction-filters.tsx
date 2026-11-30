import Chip from '@mui/material/Chip'
import FormControlLabel from '@mui/material/FormControlLabel'
import Stack from '@mui/material/Stack'
import Switch from '@mui/material/Switch'
import TextField from '@mui/material/TextField'

import { isCardLast4 } from '@/features/card-transactions/utils/payment-form'

interface TransactionFiltersProps {
  merchantName?: string
  onClearMerchant: () => void
  cardLast4: string
  onCardLast4Change: (value: string) => void
  showMyr: boolean
  onShowMyrChange: (value: boolean) => void
}

export function TransactionFilters({
  merchantName,
  onClearMerchant,
  cardLast4,
  onCardLast4Change,
  showMyr,
  onShowMyrChange,
}: TransactionFiltersProps) {
  const partialCard = cardLast4 !== '' && !isCardLast4(cardLast4)

  return (
    <Stack direction={{ xs: 'column', sm: 'row' }} spacing={2} sx={{ alignItems: { xs: 'flex-start', sm: 'center' } }}>
      <TextField
        size="small"
        label="Card last 4"
        value={cardLast4}
        onChange={(event) => onCardLast4Change(event.target.value.replace(/\D/g, '').slice(0, 4))}
        helperText={partialCard ? 'Type all 4 digits' : ' '}
        slotProps={{ htmlInput: { inputMode: 'numeric' } }}
        sx={{ width: 140 }}
      />
      {merchantName !== undefined && (
        <Chip label={`Merchant: ${merchantName}`} onDelete={onClearMerchant} sx={{ mb: { sm: 2.5 } }} />
      )}
      <FormControlLabel
        control={<Switch checked={showMyr} onChange={(event) => onShowMyrChange(event.target.checked)} />}
        label="Show amounts in MYR"
        sx={{ ml: { sm: 'auto' }, mb: { sm: 2.5 } }}
      />
    </Stack>
  )
}
