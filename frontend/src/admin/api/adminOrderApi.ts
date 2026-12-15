import { apiRequest } from '../../api/httpClient'
import type { AdminOrder, AdminOrderSummary, StatusChange } from '../types/adminOrder'
import type { PageResponse } from '../types/page'
import { toQueryString } from './query'

const BASE = '/api/v1/admin/orders'

export interface OrderFilters {
  q: string
  status: string
  from: string
  to: string
  sort: string
  page: number
}

export const searchOrders = ({ q, status, from, to, sort, page }: OrderFilters) =>
  apiRequest<PageResponse<AdminOrderSummary>>(
    `${BASE}?${toQueryString({ q: q.trim(), status, from, to, sort, page, size: 20 })}`,
  )

export const getOrder = (id: string) => apiRequest<AdminOrder>(`${BASE}/${id}`)

export const changeOrderStatus = (id: string, change: StatusChange) =>
  apiRequest<AdminOrder>(`${BASE}/${id}/status`, { method: 'PATCH', body: change })

export const saveOrderNote = (id: string, adminNote: string) =>
  apiRequest<AdminOrder>(`${BASE}/${id}/note`, { method: 'PUT', body: { adminNote } })
