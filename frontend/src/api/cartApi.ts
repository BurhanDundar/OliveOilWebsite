import type { ServerCart } from '../types/cart'
import { apiRequest } from './httpClient'

const ITEMS_PATH = '/api/v1/cart/items'

export const getCart = () => apiRequest<ServerCart>('/api/v1/cart')

export const addCartItem = (productId: string, quantity: number) =>
  apiRequest<ServerCart>(ITEMS_PATH, { method: 'POST', body: { productId, quantity } })

export const updateCartItem = (productId: string, quantity: number) =>
  apiRequest<ServerCart>(`${ITEMS_PATH}/${productId}`, { method: 'PATCH', body: { quantity } })

export const removeCartItem = (productId: string) =>
  apiRequest<ServerCart>(`${ITEMS_PATH}/${productId}`, { method: 'DELETE' })
