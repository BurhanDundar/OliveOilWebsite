import type { ProductStatus, StockState } from '../../types/adminProduct'
import type { BadgeTone } from './Badge'

export const productStatusLabels: Record<ProductStatus, { label: string; tone: BadgeTone }> = {
  ACTIVE: { label: 'Yayında', tone: 'success' },
  DRAFT: { label: 'Taslak', tone: 'warning' },
  ARCHIVED: { label: 'Arşiv', tone: 'neutral' },
}

export const stockStateLabels: Record<StockState, { label: string; tone: BadgeTone }> = {
  IN_STOCK: { label: 'Stokta', tone: 'success' },
  LOW_STOCK: { label: 'Az kaldı', tone: 'warning' },
  OUT_OF_STOCK: { label: 'Tükendi', tone: 'danger' },
}
