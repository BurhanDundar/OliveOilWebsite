import { useEffect, useRef, type ReactNode } from 'react'
import { getErrorMessage } from '../api/ApiError'
import type { Product } from '../types/product'
import { CartContext, type CartContextValue } from './cartContext'
import type { CartLine } from './cartTypes'
import { useAuth } from './useAuth'
import { useGuestCart } from './useGuestCart'
import { useProducts } from './useProducts'
import { useServerCart } from './useServerCart'
import { useToast } from './useToast'

const sumOf = (lines: CartLine[], pick: (line: CartLine) => number) =>
  lines.reduce((total, line) => total + pick(line), 0)

/**
 * Giriş yoksa sepet tarayıcıda, varsa sunucuda tutulur. Girişte misafir sepeti sunucuya taşınır.
 * Arayüz her iki durumda da aynı {@link CartContextValue} sözleşmesini görür.
 */
export const CartProvider = ({ children }: { children: ReactNode }) => {
  const { user } = useAuth()
  const { products, status: catalogStatus } = useProducts()
  const { showToast } = useToast()
  const guest = useGuestCart()
  const server = useServerCart(user?.id ?? null)
  const mergedFor = useRef<string | null>(null)

  const { load, addItem: addToServer } = server
  const { takeAll } = guest

  useEffect(() => {
    if (!user) {
      mergedFor.current = null
      return
    }
    if (mergedFor.current === user.id) return // StrictMode'da ikinci çalıştırmada tekrar birleştirme
    mergedFor.current = user.id

    const mergeGuestCart = async () => {
      for (const { productId, quantity } of takeAll()) {
        // Artık var olmayan ürün satırı atlanır; diğerleri taşınmaya devam eder.
        await addToServer(productId, quantity).catch(() => {})
      }
      await load()
    }
    mergeGuestCart().catch((error) => showToast(getErrorMessage(error), 'error'))
  }, [user, takeAll, addToServer, load, showToast])

  const productsById = new Map<string, Product>(products.map((product) => [product.id, product]))
  const toLine = (
    productId: string,
    quantity: number,
    stock?: { lineTotal: number; availableQuantity: number; available: boolean },
  ): CartLine[] => {
    const product = productsById.get(productId)
    if (!product) return []
    return [
      {
        product,
        quantity,
        lineTotal: stock?.lineTotal ?? product.price * quantity,
        availableQuantity: stock?.availableQuantity,
        available: stock?.available ?? product.inStock,
      },
    ]
  }

  const lines: CartLine[] = user
    ? (server.cart?.items.flatMap((item) => toLine(item.productId, item.quantity, item)) ?? [])
    : guest.entries.flatMap((entry) => toLine(entry.productId, entry.quantity))

  const run = async (onGuest: () => void, onServer: () => Promise<void>) => {
    if (!user) {
      onGuest()
      return true
    }
    try {
      await onServer()
      return true
    } catch (error) {
      showToast(getErrorMessage(error), 'error')
      return false
    }
  }

  const isLoading = user ? server.cart === null : catalogStatus === 'loading'

  const value: CartContextValue = {
    lines,
    itemCount: user && server.cart ? server.cart.itemCount : sumOf(lines, (line) => line.quantity),
    subtotal: user && server.cart ? server.cart.subtotal : sumOf(lines, (line) => line.lineTotal),
    status: isLoading ? 'loading' : 'ready',
    addItem: (id, quantity) => run(() => guest.addItem(id, quantity), () => server.addItem(id, quantity)),
    setQuantity: (id, quantity) => run(() => guest.setQuantity(id, quantity), () => server.setQuantity(id, quantity)),
    removeItem: (id) => run(() => guest.removeItem(id), () => server.removeItem(id)),
    reload: async () => {
      if (user) await load().catch((error) => showToast(getErrorMessage(error), 'error'))
    },
  }

  return <CartContext value={value}>{children}</CartContext>
}
