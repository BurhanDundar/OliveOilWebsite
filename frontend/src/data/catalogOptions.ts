import type { CategoryId, SortOption, Volume } from '../types/product'

/* Filtre ve sıralama seçenekleri. Ürünlerin kendisi API'den gelir (api/productApi.ts). */

export const categories: { id: CategoryId; label: string }[] = [
  { id: 'naturel-sizma', label: 'Naturel Sızma' },
  { id: 'organik', label: 'Organik' },
  { id: 'erken-hasat', label: 'Erken Hasat' },
]

export const volumes: Volume[] = ['500 ml', '750 ml', '1 L', '5 L']

export const sortOptions: { value: SortOption; label: string }[] = [
  { value: 'recommended', label: 'Önerilen' },
  { value: 'price-asc', label: 'Fiyat (Artan)' },
  { value: 'price-desc', label: 'Fiyat (Azalan)' },
  { value: 'newest', label: 'En Yeniler' },
]

export const getCategoryLabel = (id: CategoryId) => categories.find((category) => category.id === id)?.label ?? id
