import type { Product } from '../types/product'
import { useCart } from './useCart'
import { useToast } from './useToast'

/** Sepete ekler ve kullanıcıya görünür geri bildirim verir. */
export const useAddToCart = () => {
  const { addItem } = useCart()
  const { showToast } = useToast()

  return (product: Product, quantity = 1) => {
    addItem(product.id, quantity)
    showToast(`${product.name} (${product.volume}) sepete eklendi.`)
  }
}
