import type { OrderStatus } from '../../types/order'

export interface DailySales {
  date: string
  orders: number
  revenue: number
}

export interface TopProduct {
  productId: string
  name: string
  quantity: number
  revenue: number
}

export interface LowStockProduct {
  productId: string
  name: string
  sku: string
  stockQuantity: number
  lowStockThreshold: number
}

export interface Dashboard {
  days: number
  period: { revenue: number; orders: number; averageOrderValue: number }
  today: { revenue: number; orders: number }
  ordersByStatus: Record<OrderStatus, number>
  catalog: { activeProducts: number; draftProducts: number; outOfStockProducts: number; customers: number }
  dailySales: DailySales[]
  topProducts: TopProduct[]
  lowStock: LowStockProduct[]
}
