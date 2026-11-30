import Paper from '@mui/material/Paper'
import Stack from '@mui/material/Stack'
import Typography from '@mui/material/Typography'
import { skipToken } from '@reduxjs/toolkit/query'
import { useState } from 'react'
import { useSearchParams, type NavigateOptions } from 'react-router'

import { SimulatePaymentButton } from '@/features/card-transactions/components/simulate-payment-button'
import { TransactionFilters } from '@/features/card-transactions/components/transaction-filters'
import { TransactionTable } from '@/features/card-transactions/components/transaction-table'
import { isCardLast4 } from '@/features/card-transactions/utils/payment-form'
import { useGetMerchantQuery } from '@/features/merchants/api/merchants-api'

function readPage(value: string | null) {
  const page = Number.parseInt(value ?? '', 10)
  return Number.isNaN(page) || page < 0 ? 0 : page
}

export function TransactionsRoute() {
  const [searchParams, setSearchParams] = useSearchParams()
  const [showMyr, setShowMyr] = useState(false)
  const merchantId = searchParams.get('merchantId') ?? ''
  const cardLast4 = searchParams.get('cardLast4') ?? ''
  const page = readPage(searchParams.get('page'))
  const { currentData: merchant, isError: merchantMissing } = useGetMerchantQuery(merchantId || skipToken)

  function updateParams(changes: Record<string, string>, options?: NavigateOptions) {
    setSearchParams(
      (current) => {
        const next = new URLSearchParams(current)
        for (const [key, value] of Object.entries(changes)) {
          if (value) {
            next.set(key, value)
          } else {
            next.delete(key)
          }
        }
        return next
      },
      options,
    )
  }

  let merchantName: string | undefined
  if (merchantId) {
    merchantName = merchant?.name ?? (merchantMissing ? 'unknown' : '…')
  }

  return (
    <Paper sx={{ p: 2 }}>
      <Stack spacing={2}>
        <Stack direction="row" sx={{ alignItems: 'center', justifyContent: 'space-between' }}>
          <Typography variant="subtitle1" component="h2">
            Card transactions
          </Typography>
          {merchant && <SimulatePaymentButton merchant={merchant} />}
        </Stack>
        <TransactionFilters
          merchantName={merchantName}
          onClearMerchant={() => updateParams({ merchantId: '', page: '' })}
          cardLast4={cardLast4}
          onCardLast4Change={(value) =>
            // Navigations run in a transition by default; a controlled input needs the update right away.
            updateParams({ cardLast4: value, page: '' }, { replace: true, flushSync: true })
          }
          showMyr={showMyr}
          onShowMyrChange={setShowMyr}
        />
        <TransactionTable
          merchantId={merchantId || undefined}
          cardLast4={isCardLast4(cardLast4) ? cardLast4 : undefined}
          page={page}
          onPageChange={(value) => updateParams({ page: value > 0 ? String(value) : '' })}
          onMerchantSelect={(id) => updateParams({ merchantId: id, page: '' })}
          showMyr={showMyr}
        />
      </Stack>
    </Paper>
  )
}
