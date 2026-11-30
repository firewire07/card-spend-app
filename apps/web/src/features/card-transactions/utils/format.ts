const dateTimeFormat = new Intl.DateTimeFormat(undefined, { dateStyle: 'medium', timeStyle: 'short' })
const dateFormat = new Intl.DateTimeFormat(undefined, { dateStyle: 'medium' })

export function formatAmount(amount: number, currency: string) {
  return new Intl.NumberFormat(undefined, { style: 'currency', currency }).format(amount)
}

export function formatDateTime(instant: string) {
  return dateTimeFormat.format(new Date(instant))
}

export function formatDate(isoDate: string) {
  return dateFormat.format(new Date(`${isoDate}T00:00:00`))
}
