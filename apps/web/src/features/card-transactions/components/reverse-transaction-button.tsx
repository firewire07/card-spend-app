import Alert from '@mui/material/Alert'
import Button from '@mui/material/Button'
import Dialog from '@mui/material/Dialog'
import DialogActions from '@mui/material/DialogActions'
import DialogContent from '@mui/material/DialogContent'
import DialogContentText from '@mui/material/DialogContentText'
import DialogTitle from '@mui/material/DialogTitle'
import Stack from '@mui/material/Stack'
import { useState } from 'react'

import { ApiErrorAlert } from '@/components/api-error-alert'
import { useReverseTransactionMutation } from '@/features/card-transactions/api/card-transactions-api'
import type { CardTransaction } from '@/features/card-transactions/types'
import { formatAmount } from '@/features/card-transactions/utils/format'

const conflictMessages: Record<string, string> = {
  INVALID_STATE: 'This transaction was already reversed. The list now shows its latest status.',
  CONCURRENT_MODIFICATION:
    'Someone changed this transaction at the same moment. The list is refreshed; check it and try again.',
}

interface ReverseTransactionButtonProps {
  transaction: CardTransaction
}

export function ReverseTransactionButton({ transaction }: ReverseTransactionButtonProps) {
  const [open, setOpen] = useState(false)
  const [reverseTransaction, { isLoading, error, reset }] = useReverseTransactionMutation()
  const conflict = error?.code ? conflictMessages[error.code] : undefined

  function close() {
    setOpen(false)
    reset()
  }

  async function confirm() {
    const result = await reverseTransaction(transaction.id)
    if (result.data) {
      close()
    }
  }

  return (
    <>
      <Button
        size="small"
        color="warning"
        disabled={transaction.status !== 'AUTHORISED'}
        onClick={() => setOpen(true)}
      >
        Reverse
      </Button>
      <Dialog open={open} onClose={close} maxWidth="xs" fullWidth>
        <DialogTitle>Reverse this transaction?</DialogTitle>
        <DialogContent>
          <DialogContentText>
            {formatAmount(transaction.amount, transaction.currency)} on card •••• {transaction.cardLast4} at{' '}
            {transaction.merchantName}. A reversal cannot be undone.
          </DialogContentText>
          {conflict && (
            <Alert severity="warning" sx={{ mt: 2 }}>
              {conflict}
            </Alert>
          )}
          {error && !conflict && (
            <Stack sx={{ mt: 2 }}>
              <ApiErrorAlert error={error} action="reverse the transaction" />
            </Stack>
          )}
        </DialogContent>
        <DialogActions>
          <Button onClick={close}>{conflict ? 'Close' : 'Keep it'}</Button>
          {!conflict && (
            <Button color="warning" variant="contained" loading={isLoading} onClick={confirm}>
              Reverse
            </Button>
          )}
        </DialogActions>
      </Dialog>
    </>
  )
}
