import type { CategoryId, ProductImage, Volume } from '../../types/product'

export type ProductStatus = 'ACTIVE' | 'DRAFT' | 'ARCHIVED'
export type StockState = 'IN_STOCK' | 'LOW_STOCK' | 'OUT_OF_STOCK'
export type StockFilter = 'LOW' | 'OUT'

export type { ProductImage } from '../../types/product'

export interface AdminProduct {
  id: string
  slug: string
  sku: string
  name: string
  category: CategoryId
  volume: Volume
  price: number
  compareAtPrice: number | null
  discountPercent: number
  shortDescription: string
  description: string | null
  highlights: string[]
  featured: boolean
  status: ProductStatus
  stockQuantity: number
  lowStockThreshold: number
  stockState: StockState
  images: ProductImage[]
  createdAt: string
  updatedAt: string
}

export interface ProductRequest {
  name: string
  sku?: string
  category: string
  volume: string
  price: number
  compareAtPrice: number | null
  shortDescription: string
  description: string | null
  highlights: string[]
  featured: boolean
  lowStockThreshold: number
  /** Yalnızca oluşturmada kullanılır. */
  initialStock?: number
}

export interface StockMovement {
  id: string
  delta: number
  stockAfter: number
  reason: 'INITIAL' | 'ORDER_PLACED' | 'ORDER_CANCELLED' | 'ADMIN_ADJUSTMENT'
  note: string | null
  actorEmail: string | null
  orderId: string | null
  createdAt: string
}

export interface ProductListQuery {
  q: string
  status: ProductStatus | ''
  category: CategoryId | ''
  stock: StockFilter | ''
  sort: string
  page: number
}
