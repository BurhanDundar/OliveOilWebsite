import { createContext } from 'react'
import type { Product } from '../types/product'

export interface ProductsContextValue {
  status: 'loading' | 'ready' | 'error'
  products: Product[]
  reload: () => void
}

export const ProductsContext = createContext<ProductsContextValue | null>(null)
