import type { CartEntry } from './cartTypes'

const STORAGE_KEY = 'TurkseverOliveOil-cart'

const isCartEntry = (value: unknown): value is CartEntry =>
  typeof value === 'object' &&
  value !== null &&
  typeof (value as CartEntry).productId === 'string' &&
  Number.isInteger((value as CartEntry).quantity) &&
  (value as CartEntry).quantity > 0

export const loadCart = (): CartEntry[] => {
  try {
    const parsed: unknown = JSON.parse(localStorage.getItem(STORAGE_KEY) ?? '[]')
    return Array.isArray(parsed) ? parsed.filter(isCartEntry) : []
  } catch {
    return []
  }
}

export const saveCart = (entries: CartEntry[]) => {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(entries))
  } catch {
    // Depolama kapalı/dolu olabilir; sepet yalnızca bu oturumda kalır.
  }
}
