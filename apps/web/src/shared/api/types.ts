// Same shape as PageResponse in the Spring API.
export interface Page<T> {
  content: T[]
  page: number
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
}
