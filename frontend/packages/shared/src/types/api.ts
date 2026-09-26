export interface ApiResponse<T> {
  code: string
  message: string
  data: T | null
  timestamp: string
  traceId: string
}

export interface PageResponse<T> {
  records: T[]
  page: number
  size: number
  total: number
  pages: number
}

export interface PageQuery {
  page: number
  size: number
}

export type Money = string
export type EntityId = string
