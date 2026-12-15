import { createContext } from 'react'
import type { CartLine } from './cartTypes'

export interface CartContextValue {
  lines: CartLine[]
  itemCount: number
  subtotal: number
  addItem: (productId: string, quantity: number) => void
  setQuantity: (productId: string, quantity: number) => void
  removeItem: (productId: string) => void
}

export const CartContext = createContext<CartContextValue | null>(null)
