export type CategoryId = 'naturel-sizma' | 'organik' | 'erken-hasat'
export type Volume = '500 ml' | '750 ml' | '1 L' | '5 L'
export type SortOption = 'recommended' | 'price-asc' | 'price-desc' | 'newest'

export interface ProductImage {
  id: string
  url: string
  alt: string
  position: number
}

export interface Product {
  id: string
  slug: string
  name: string
  category: CategoryId
  volume: Volume
  /** Türk lirası, KDV dahil. Örnek (demo) fiyattır. */
  price: number
  /** İndirim öncesi fiyat; indirim yoksa null. */
  oldPrice: number | null
  discountPercent: number
  /** false ise ürün tükenmiştir ve sepete eklenemez. */
  inStock: boolean
  /** Ana görsel (galerideki ilk görsel); görsel yoksa boş. */
  image: string
  /** Tüm görseller, sıralı. */
  images: ProductImage[]
  imageAlt: string
  shortDescription: string
  highlights: string[]
  featured: boolean
  /** "En Yeniler" sıralaması için ISO tarih-saat. */
  createdAt: string
}
