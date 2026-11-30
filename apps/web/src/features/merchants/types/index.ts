export type MerchantCategory = 'FOOD' | 'FUEL' | 'ATM' | 'RETAIL' | 'OTHER'

export interface Merchant {
  id: string
  googlePlaceId: string
  name: string
  address: string | null
  latitude: number
  longitude: number
  category: MerchantCategory
  createdAt: string
}
