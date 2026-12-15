import { useCallback, useRef, useState } from 'react'
import * as cartApi from '../api/cartApi'
import type { ServerCart } from '../types/cart'

interface OwnedCart {
  ownerId: string
  cart: ServerCart
}

/** Giriş yapmış kullanıcının sepeti: gerçek veri sunucudadır, burada yalnızca son yanıt tutulur. */
export const useServerCart = (userId: string | null) => {
  const [owned, setOwned] = useState<OwnedCart | null>(null)
  const latestRequest = useRef(0)

  // Başka bir kullanıcıya ait (eski) sepet hiçbir zaman gösterilmez.
  const cart = owned && owned.ownerId === userId ? owned.cart : null

  /** Yarışan isteklerde yalnızca en son başlatılanın yanıtı uygulanır. */
  const apply = useCallback(
    async (call: () => Promise<ServerCart>) => {
      if (!userId) return
      const requestId = ++latestRequest.current
      const result = await call()
      if (requestId === latestRequest.current) setOwned({ ownerId: userId, cart: result })
    },
    [userId],
  )

  return {
    cart,
    load: useCallback(() => apply(cartApi.getCart), [apply]),
    addItem: useCallback((id: string, quantity: number) => apply(() => cartApi.addCartItem(id, quantity)), [apply]),
    setQuantity: useCallback(
      (id: string, quantity: number) => apply(() => cartApi.updateCartItem(id, quantity)),
      [apply],
    ),
    removeItem: useCallback((id: string) => apply(() => cartApi.removeCartItem(id)), [apply]),
  }
}
