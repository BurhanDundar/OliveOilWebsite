import type { OrderItem, OrderStatus, ShippingAddress } from '../../types/order'

export interface AdminOrderSummary {
  id: string
  code: string
  status: OrderStatus
  total: number
  itemCount: number
  customerEmail: string | null
  customerName: string
  shippingCity: string
  trackingNumber: string | null
  createdAt: string
}

export interface StatusHistoryEntry {
  from: OrderStatus | null
  to: OrderStatus
  note: string | null
  actorEmail: string
  createdAt: string
}

export interface AdminOrder {
  id: string
  code: string
  status: OrderStatus
  allowedNextStatuses: OrderStatus[]
  total: number
  customer: { id: string; email: string; fullName: string } | null
  shippingAddress: ShippingAddress
  items: OrderItem[]
  trackingNumber: string | null
  adminNote: string | null
  history: StatusHistoryEntry[]
  createdAt: string
  updatedAt: string
}

export interface StatusChange {
  status: OrderStatus
  trackingNumber?: string
  note?: string
}
