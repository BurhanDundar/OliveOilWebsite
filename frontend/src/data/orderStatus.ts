import type { Order } from '../types/order'

export const orderStatusLabels: Record<Order['status'], string> = {
  PENDING_PAYMENT: 'Ödeme bekleniyor',
}
