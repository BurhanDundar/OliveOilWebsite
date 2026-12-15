import { createContext } from 'react'
import type { CartLine } from './cartTypes'

export interface CartContextValue {
  lines: CartLine[]
  itemCount: number
  subtotal: number
  /** Sepet (ve katalog) henüz yükleniyorsa 'loading'. */
  status: 'loading' | 'ready'
  /** Her işlem başarıyı döner; hatayı kullanıcıya sağlayıcı bildirir. */
  addItem: (productId: string, quantity: number) => Promise<boolean>
  setQuantity: (productId: string, quantity: number) => Promise<boolean>
  removeItem: (productId: string) => Promise<boolean>
  /** Sunucu sepetini yeniden okur (ör. sipariş sonrası). Misafir sepetinde işlem yapmaz. */
  reload: () => Promise<void>
}

export const CartContext = createContext<CartContextValue | null>(null)
