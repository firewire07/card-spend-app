import type { MerchantCategory } from '@/features/merchants/types'

export const categoryLabels: Record<MerchantCategory, string> = {
  FOOD: 'Food & drink',
  FUEL: 'Fuel',
  ATM: 'ATM & bank',
  RETAIL: 'Retail',
  OTHER: 'Other',
}
