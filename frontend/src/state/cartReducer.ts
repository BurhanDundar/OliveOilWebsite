import { MAX_QUANTITY, MIN_QUANTITY, type CartEntry } from './cartTypes'

export type CartAction =
  | { type: 'add'; productId: string; quantity: number }
  | { type: 'setQuantity'; productId: string; quantity: number }
  | { type: 'remove'; productId: string }
  | { type: 'clear' }

const clampQuantity = (quantity: number) => Math.min(MAX_QUANTITY, Math.max(MIN_QUANTITY, quantity))

export const cartReducer = (entries: CartEntry[], action: CartAction): CartEntry[] => {
  switch (action.type) {
    case 'add': {
      const existing = entries.find((entry) => entry.productId === action.productId)
      if (!existing) {
        return [...entries, { productId: action.productId, quantity: clampQuantity(action.quantity) }]
      }
      return entries.map((entry) =>
        entry.productId === action.productId
          ? { ...entry, quantity: clampQuantity(entry.quantity + action.quantity) }
          : entry,
      )
    }
    case 'setQuantity':
      return entries.map((entry) =>
        entry.productId === action.productId ? { ...entry, quantity: clampQuantity(action.quantity) } : entry,
      )
    case 'remove':
      return entries.filter((entry) => entry.productId !== action.productId)
    case 'clear':
      return []
  }
}
