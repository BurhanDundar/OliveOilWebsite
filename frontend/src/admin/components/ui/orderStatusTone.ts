import type { OrderStatus } from '../../../types/order'
import type { BadgeTone } from './Badge'

export const orderStatusTone: Record<OrderStatus, BadgeTone> = {
  PENDING_PAYMENT: 'warning',
  PAID: 'info',
  PREPARING: 'info',
  SHIPPED: 'info',
  DELIVERED: 'success',
  CANCELLED: 'danger',
}
