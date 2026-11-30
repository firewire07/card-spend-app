export interface ApiError {
  timestamp?: string
  status: number
  error?: string // HTTP reason phrase, e.g. "Not Found"
  code: string // stable machine code, e.g. NOT_FOUND, VALIDATION_FAILED
  message: string
  path?: string
  correlationId?: string
  violations?: { field: string; message: string }[]
}

export interface Page<T> {
  content: T[]
  page: number
  totalElements: number
  totalPages: number
  first: boolean
  last: boolean
}
