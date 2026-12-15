import { useEffect, useMemo, useReducer, type ReactNode } from 'react'
import { getProductById } from '../data/products'
import { cartReducer } from './cartReducer'
import { CartContext, type CartContextValue } from './cartContext'
import { loadCart, saveCart } from './cartStorage'
import type { CartLine } from './cartTypes'

export const CartProvider = ({ children }: { children: ReactNode }) => {
  const [entries, dispatch] = useReducer(cartReducer, undefined, loadCart)

  useEffect(() => {
    saveCart(entries)
  }, [entries])

  const value = useMemo<CartContextValue>(() => {
    const lines = entries.flatMap<CartLine>(({ productId, quantity }) => {
      const product = getProductById(productId)
      return product ? [{ product, quantity, lineTotal: product.price * quantity }] : []
    })

    return {
      lines,
      itemCount: lines.reduce((sum, line) => sum + line.quantity, 0),
      subtotal: lines.reduce((sum, line) => sum + line.lineTotal, 0),
      addItem: (productId, quantity) => dispatch({ type: 'add', productId, quantity }),
      setQuantity: (productId, quantity) => dispatch({ type: 'setQuantity', productId, quantity }),
      removeItem: (productId) => dispatch({ type: 'remove', productId }),
    }
  }, [entries])

  return <CartContext value={value}>{children}</CartContext>
}
