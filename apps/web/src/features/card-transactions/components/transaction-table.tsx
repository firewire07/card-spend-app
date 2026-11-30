import Chip from '@mui/material/Chip'
import LinearProgress from '@mui/material/LinearProgress'
import Link from '@mui/material/Link'
import Stack from '@mui/material/Stack'
import Table from '@mui/material/Table'
import TableBody from '@mui/material/TableBody'
import TableCell from '@mui/material/TableCell'
import TableContainer from '@mui/material/TableContainer'
import TableHead from '@mui/material/TableHead'
import TablePagination from '@mui/material/TablePagination'
import TableRow from '@mui/material/TableRow'
import Typography from '@mui/material/Typography'

import { ApiErrorAlert } from '@/components/api-error-alert'
import { useGetTransactionsQuery } from '@/features/card-transactions/api/card-transactions-api'
import { MyrAmount } from '@/features/card-transactions/components/myr-amount'
import { ReverseTransactionButton } from '@/features/card-transactions/components/reverse-transaction-button'
import { formatAmount, formatDateTime } from '@/features/card-transactions/utils/format'

const PAGE_SIZE = 10

interface TransactionTableProps {
  merchantId?: string
  cardLast4?: string
  page: number
  onPageChange: (page: number) => void
  onMerchantSelect: (merchantId: string) => void
  showMyr: boolean
}

export function TransactionTable({
  merchantId,
  cardLast4,
  page,
  onPageChange,
  onMerchantSelect,
  showMyr,
}: TransactionTableProps) {
  const { data, error, isLoading, isFetching } = useGetTransactionsQuery(
    { merchantId, cardLast4, page, size: PAGE_SIZE },
    { refetchOnFocus: true },
  )

  if (isLoading) {
    return <LinearProgress aria-label="Loading transactions" />
  }
  if (error) {
    return <ApiErrorAlert error={error} action="load transactions" />
  }
  if (!data || data.totalElements === 0) {
    return (
      <Typography variant="body2" color="text.secondary" sx={{ py: 2 }}>
        No transactions match these filters.
      </Typography>
    )
  }

  return (
    <>
      <TableContainer sx={{ opacity: isFetching ? 0.5 : 1, transition: 'opacity 150ms' }}>
        <Table size="small">
          <TableHead>
            <TableRow>
              <TableCell>When</TableCell>
              <TableCell>Merchant</TableCell>
              <TableCell>Card</TableCell>
              <TableCell align="right">Amount</TableCell>
              <TableCell>Status</TableCell>
              <TableCell />
            </TableRow>
          </TableHead>
          <TableBody>
            {data.content.map((transaction) => {
              const reversed = transaction.status === 'REVERSED'
              return (
                <TableRow key={transaction.id} hover>
                  <TableCell sx={{ whiteSpace: 'nowrap' }}>{formatDateTime(transaction.transactedAt)}</TableCell>
                  <TableCell>
                    <Link component="button" variant="body2" onClick={() => onMerchantSelect(transaction.merchantId)}>
                      {transaction.merchantName}
                    </Link>
                  </TableCell>
                  <TableCell sx={{ whiteSpace: 'nowrap' }}>•••• {transaction.cardLast4}</TableCell>
                  <TableCell align="right">
                    <Stack sx={{ alignItems: 'flex-end' }}>
                      <Typography
                        variant="body2"
                        sx={{ fontWeight: 500, textDecoration: reversed ? 'line-through' : 'none' }}
                      >
                        {formatAmount(transaction.amount, transaction.currency)}
                      </Typography>
                      {showMyr && transaction.currency !== 'MYR' && <MyrAmount transactionId={transaction.id} />}
                    </Stack>
                  </TableCell>
                  <TableCell>
                    <Chip
                      size="small"
                      variant="outlined"
                      color={reversed ? 'default' : 'success'}
                      label={reversed ? 'Reversed' : 'Authorised'}
                    />
                  </TableCell>
                  <TableCell align="right">
                    <ReverseTransactionButton transaction={transaction} />
                  </TableCell>
                </TableRow>
              )
            })}
          </TableBody>
        </Table>
      </TableContainer>
      <TablePagination
        component="div"
        count={data.totalElements}
        page={page}
        rowsPerPage={PAGE_SIZE}
        rowsPerPageOptions={[]}
        onPageChange={(_event, value) => onPageChange(value)}
      />
    </>
  )
}
