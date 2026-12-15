import { useCallback, useEffect, useReducer, useRef } from 'react'
import { cartReducer } from './cartReducer'
import { loadCart, saveCart } from './cartStorage'
import type { CartEntry } from './cartTypes'

/** Giriş yapmamış ziyaretçinin sepeti: tarayıcıda (localStorage) tutulur. */
export const useGuestCart = () => {
  const [entries, dispatch] = useReducer(cartReducer, undefined, loadCart)
  const latestEntries = useRef(entries)

  useEffect(() => {
    latestEntries.current = entries
    saveCart(entries)
  }, [entries])

  const addItem = useCallback(
    (productId: string, quantity: number) => dispatch({ type: 'add', productId, quantity }),
    [],
  )
  const setQuantity = useCallback(
    (productId: string, quantity: number) => dispatch({ type: 'setQuantity', productId, quantity }),
    [],
  )
  const removeItem = useCallback((productId: string) => dispatch({ type: 'remove', productId }), [])

  /** Girişte sunucu sepetine taşımak için tüm satırları alır ve yerel sepeti boşaltır. */
  const takeAll = useCallback((): CartEntry[] => {
    const taken = latestEntries.current
    dispatch({ type: 'clear' })
    return taken
  }, [])

  return { entries, addItem, setQuantity, removeItem, takeAll }
}
