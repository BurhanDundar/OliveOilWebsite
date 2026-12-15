import type { OrderStatus } from '../types/order'

export const orderStatusLabels: Record<OrderStatus, string> = {
  PENDING_PAYMENT: 'Ödeme bekleniyor',
  PAID: 'Ödeme alındı',
  PREPARING: 'Hazırlanıyor',
  SHIPPED: 'Kargoda',
  DELIVERED: 'Teslim edildi',
  CANCELLED: 'İptal edildi',
}
