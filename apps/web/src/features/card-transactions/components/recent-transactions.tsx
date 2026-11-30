import Chip from '@mui/material/Chip'
import LinearProgress from '@mui/material/LinearProgress'
import List from '@mui/material/List'
import ListItem from '@mui/material/ListItem'
import ListItemText from '@mui/material/ListItemText'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'

import { ApiErrorAlert } from '@/components/api-error-alert'
import { useGetTransactionsQuery } from '@/features/card-transactions/api/card-transactions-api'

const RECENT_COUNT = 10

const transactedAt = new Intl.DateTimeFormat(undefined, { dateStyle: 'medium', timeStyle: 'short' })

function formatAmount(amount: number, currency: string) {
  return new Intl.NumberFormat(undefined, { style: 'currency', currency }).format(amount)
}

interface RecentTransactionsProps {
  merchantId: string
}

export function RecentTransactions({ merchantId }: RecentTransactionsProps) {
  const { currentData: page, error } = useGetTransactionsQuery(
    { merchantId, size: RECENT_COUNT },
    { refetchOnFocus: true },
  )

  if (error) {
    return <ApiErrorAlert error={error} action="load card spend" />
  }
  if (!page) {
    return <LinearProgress aria-label="Loading card spend" />
  }
  if (page.totalElements === 0) {
    return (
      <Typography variant="body2" color="text.secondary">
        No card spend at this merchant yet.
      </Typography>
    )
  }

  return (
    <Stack spacing={1}>
      <Stack direction="row" sx={{ alignItems: 'baseline', justifyContent: 'space-between' }}>
        <Typography variant="subtitle2" component="h4">
          Latest card spend
        </Typography>
        <Typography variant="caption" color="text.secondary">
          {page.content.length} of {page.totalElements}
        </Typography>
      </Stack>
      <List dense disablePadding>
        {page.content.map((transaction) => {
          const reversed = transaction.status === 'REVERSED'
          return (
            <ListItem
              key={transaction.id}
              disableGutters
              secondaryAction={
                <Stack direction="row" spacing={1} sx={{ alignItems: 'center' }}>
                  {reversed && <Chip size="small" label="Reversed" />}
                  <Typography
                    variant="body2"
                    sx={{ fontWeight: 500, textDecoration: reversed ? 'line-through' : 'none' }}
                  >
                    {formatAmount(transaction.amount, transaction.currency)}
                  </Typography>
                </Stack>
              }
            >
              <ListItemText
                primary={`Card •••• ${transaction.cardLast4}`}
                secondary={transactedAt.format(new Date(transaction.transactedAt))}
              />
            </ListItem>
          )
        })}
      </List>
    </Stack>
  )
}
