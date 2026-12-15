import type { Product } from '../types/product'

/** Kalıcı olarak saklanan sepet satırı: yalnızca id ve adet. */
export interface CartEntry {
  productId: string
  quantity: number
}

/** Ekranda gösterilen, ürün bilgisiyle zenginleştirilmiş satır. */
export interface CartLine {
  product: Product
  quantity: number
  lineTotal: number
  /** Yalnızca sunucu sepetinde bilinir; misafir sepetinde stok denetlenmez (sunucu taşırken denetler). */
  availableQuantity?: number
  available: boolean
}

export const MIN_QUANTITY = 1
export const MAX_QUANTITY = 99
