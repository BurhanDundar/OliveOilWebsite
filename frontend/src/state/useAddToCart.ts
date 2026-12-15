import type { Product } from '../types/product'
import { useCart } from './useCart'
import { useToast } from './useToast'

/** Sepete ekler; başarılıysa kullanıcıya görünür geri bildirim verir (hatayı sepet sağlayıcısı bildirir). */
export const useAddToCart = () => {
  const { addItem } = useCart()
  const { showToast } = useToast()

  return async (product: Product, quantity = 1) => {
    if (await addItem(product.id, quantity)) {
      showToast(`${product.name} (${product.volume}) sepete eklendi.`)
    }
  }
}
