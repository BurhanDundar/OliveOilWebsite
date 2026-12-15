import type { Order, ShippingAddress } from '../types/order'
import { apiRequest } from './httpClient'

const ORDERS_PATH = '/api/v1/orders'

/** Sipariş içeriği gönderilmez; sunucu mevcut sepetten ve güncel fiyatlardan oluşturur. */
export const placeOrder = (shippingAddress: ShippingAddress) =>
  apiRequest<Order>(ORDERS_PATH, { method: 'POST', body: { shippingAddress } })

export const fetchOrders = () => apiRequest<Order[]>(ORDERS_PATH)

export const cancelOrder = (orderId: string) =>
  apiRequest<Order>(`${ORDERS_PATH}/${orderId}/cancel`, { method: 'POST' })

export const fetchOrder = (orderId: string) => apiRequest<Order>(`${ORDERS_PATH}/${orderId}`)
