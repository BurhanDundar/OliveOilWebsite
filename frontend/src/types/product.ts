export type CategoryId = 'naturel-sizma' | 'organik' | 'erken-hasat'
export type Volume = '500 ml' | '750 ml' | '1 L' | '5 L'
export type SortOption = 'recommended' | 'price-asc' | 'price-desc' | 'newest'

export interface Product {
  id: string
  slug: string
  name: string
  category: CategoryId
  volume: Volume
  /** Türk lirası, KDV dahil. Örnek (demo) fiyattır. */
  price: number
  image: string
  imageAlt: string
  shortDescription: string
  highlights: string[]
  featured: boolean
  /** "En Yeniler" sıralaması için ISO tarih-saat. */
  createdAt: string
}
