import AddCardIcon from '@mui/icons-material/AddCard'
import Button from '@mui/material/Button'
import Dialog from '@mui/material/Dialog'
import DialogActions from '@mui/material/DialogActions'
import DialogContent from '@mui/material/DialogContent'
import DialogContentText from '@mui/material/DialogContentText'
import DialogTitle from '@mui/material/DialogTitle'
import MenuItem from '@mui/material/MenuItem'
import Snackbar from '@mui/material/Snackbar'
import Stack from '@mui/material/Stack'
import TextField from '@mui/material/TextField'
import { useState, type ChangeEvent, type FormEvent } from 'react'

import { ApiErrorAlert } from '@/components/api-error-alert'
import { useCreateTransactionMutation } from '@/features/card-transactions/api/card-transactions-api'
import type { CardTransaction, MerchantRef } from '@/features/card-transactions/types'
import { formatAmount } from '@/features/card-transactions/utils/format'
import {
  PAYMENT_CURRENCIES,
  toNewTransaction,
  validatePayment,
  violationErrors,
  type PaymentFormErrors,
  type PaymentFormValues,
} from '@/features/card-transactions/utils/payment-form'

interface SimulatePaymentButtonProps {
  merchant: MerchantRef
}

export function SimulatePaymentButton({ merchant }: SimulatePaymentButtonProps) {
  const [open, setOpen] = useState(false)
  const [recorded, setRecorded] = useState<CardTransaction | null>(null)

  return (
    <>
      <Button variant="outlined" size="small" startIcon={<AddCardIcon />} onClick={() => setOpen(true)}>
        Simulate card payment
      </Button>
      <Dialog open={open} onClose={() => setOpen(false)} maxWidth="xs" fullWidth>
        <PaymentForm
          merchant={merchant}
          onCancel={() => setOpen(false)}
          onRecorded={(transaction) => {
            setOpen(false)
            setRecorded(transaction)
          }}
        />
      </Dialog>
      <Snackbar
        open={recorded !== null}
        autoHideDuration={4000}
        onClose={() => setRecorded(null)}
        message={
          recorded &&
          `Recorded ${formatAmount(recorded.amount, recorded.currency)} on card •••• ${recorded.cardLast4}`
        }
      />
    </>
  )
}

interface PaymentFormProps {
  merchant: MerchantRef
  onCancel: () => void
  onRecorded: (transaction: CardTransaction) => void
}

function PaymentForm({ merchant, onCancel, onRecorded }: PaymentFormProps) {
  const [idempotencyKey] = useState(() => crypto.randomUUID())
  const [values, setValues] = useState<PaymentFormValues>({ cardLast4: '', amount: '', currency: 'MYR' })
  const [errors, setErrors] = useState<PaymentFormErrors>({})
  const [createTransaction, { isLoading, error }] = useCreateTransactionMutation()
  const serverErrors = violationErrors(error && 'violations' in error ? error.violations : undefined)
  const fieldErrors = { ...serverErrors, ...errors }

  function update(field: keyof PaymentFormValues) {
    return (event: ChangeEvent<HTMLInputElement>) => {
      setValues((current) => ({ ...current, [field]: event.target.value }))
      setErrors((current) => ({ ...current, [field]: undefined }))
    }
  }

  async function submit(event: FormEvent) {
    event.preventDefault()
    const found = validatePayment(values)
    setErrors(found)
    if (Object.keys(found).length > 0) {
      return
    }
    const result = await createTransaction({ idempotencyKey, transaction: toNewTransaction(merchant.id, values) })
    if (result.data) {
      onRecorded(result.data)
    }
  }

  return (
    <form onSubmit={submit} noValidate>
      <DialogTitle>Simulate card payment</DialogTitle>
      <DialogContent>
        <Stack spacing={2}>
          <DialogContentText variant="body2">
            Fill in to simulate transaction at {merchant.name}.
          </DialogContentText>
          <TextField
            label="Card last 4 digits"
            value={values.cardLast4}
            onChange={update('cardLast4')}
            error={Boolean(fieldErrors.cardLast4)}
            helperText={fieldErrors.cardLast4 ?? ' '}
            slotProps={{ htmlInput: { inputMode: 'numeric', maxLength: 4 } }}
            autoFocus
          />
          <Stack direction="row" spacing={2}>
            <TextField
              label="Amount"
              value={values.amount}
              onChange={update('amount')}
              error={Boolean(fieldErrors.amount)}
              helperText={fieldErrors.amount ?? ' '}
              slotProps={{ htmlInput: { inputMode: 'decimal' } }}
              sx={{ flex: 1 }}
            />
            <TextField
              select
              label="Currency"
              value={values.currency}
              onChange={update('currency')}
              error={Boolean(fieldErrors.currency)}
              helperText={fieldErrors.currency ?? ' '}
              sx={{ width: 110 }}
            >
              {PAYMENT_CURRENCIES.map((currency) => (
                <MenuItem key={currency} value={currency}>
                  {currency}
                </MenuItem>
              ))}
            </TextField>
          </Stack>
          {error && Object.keys(serverErrors).length === 0 && (
            <ApiErrorAlert error={error} action="record the payment" />
          )}
        </Stack>
      </DialogContent>
      <DialogActions>
        <Button onClick={onCancel}>Cancel</Button>
        <Button type="submit" variant="contained" loading={isLoading}>
          Record payment
        </Button>
      </DialogActions>
    </form>
  )
}
