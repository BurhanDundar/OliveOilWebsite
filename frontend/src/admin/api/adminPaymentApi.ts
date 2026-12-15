import { apiRequest } from '../../api/httpClient'

export interface AdminPayment {
  id: string
  provider: string
  amount: number
  status: 'INITIATED' | 'SUCCEEDED' | 'FAILED' | 'REVIEW_REQUIRED'
  failureReason: string | null
  createdAt: string
  completedAt: string | null
}

export const fetchOrderPayments = (orderId: string) =>
  apiRequest<AdminPayment[]>(`/api/v1/admin/orders/${orderId}/payments`)
