import type { AdminProduct, ProductRequest } from '../types/adminProduct'

/** Form alanları metin olarak tutulur; sayıya çevirme gönderirken yapılır. */
export interface ProductFormValues {
  name: string
  sku: string
  category: string
  volume: string
  price: string
  compareAtPrice: string
  shortDescription: string
  description: string
  highlights: string
  featured: boolean
  lowStockThreshold: string
  initialStock: string
}

export type ProductFormErrors = Partial<Record<keyof ProductFormValues, string>>

export const emptyProductForm: ProductFormValues = {
  name: '',
  sku: '',
  category: 'naturel-sizma',
  volume: '750 ml',
  price: '',
  compareAtPrice: '',
  shortDescription: '',
  description: '',
  highlights: '',
  featured: false,
  lowStockThreshold: '5',
  initialStock: '0',
}

export const toFormValues = (product: AdminProduct): ProductFormValues => ({
  name: product.name,
  sku: product.sku,
  category: product.category,
  volume: product.volume,
  price: String(product.price),
  compareAtPrice: product.compareAtPrice === null ? '' : String(product.compareAtPrice),
  shortDescription: product.shortDescription,
  description: product.description ?? '',
  highlights: product.highlights.join('\n'),
  featured: product.featured,
  lowStockThreshold: String(product.lowStockThreshold),
  initialStock: '0',
})

/** "749,50" ve "749.50" ikisi de kabul edilir; geçersizse NaN. */
export const parseMoney = (text: string) => {
  const normalized = text.trim().replace(',', '.')
  return /^\d+(\.\d{1,2})?$/.test(normalized) ? Number(normalized) : Number.NaN
}

const parseCount = (text: string) => (/^\d+$/.test(text.trim()) ? Number(text.trim()) : Number.NaN)

export const parseHighlights = (text: string) =>
  text
    .split('\n')
    .map((line) => line.trim())
    .filter(Boolean)

/** Sunucu doğrulamasının ön kontrolü: hızlı geri bildirim içindir, güvenlik sunucudadır. */
export const validateProductForm = (values: ProductFormValues, isNew: boolean): ProductFormErrors => {
  const errors: ProductFormErrors = {}
  const price = parseMoney(values.price)
  if (!values.name.trim()) errors.name = 'Ürün adı zorunludur.'
  if (!values.shortDescription.trim()) errors.shortDescription = 'Kısa açıklama zorunludur.'
  if (Number.isNaN(price) || price <= 0) errors.price = 'Geçerli bir fiyat girin (ör. 749,00).'
  if (values.compareAtPrice.trim()) {
    const compareAt = parseMoney(values.compareAtPrice)
    if (Number.isNaN(compareAt)) errors.compareAtPrice = 'Geçerli bir eski fiyat girin.'
    else if (!Number.isNaN(price) && compareAt <= price) errors.compareAtPrice = 'Eski fiyat, güncel fiyattan yüksek olmalıdır.'
  }
  if (values.sku.trim() && !/^[A-Za-z0-9][A-Za-z0-9-]{2,39}$/.test(values.sku.trim())) {
    errors.sku = 'SKU 3-40 karakter olmalı; harf, rakam ve tire içerebilir.'
  }
  if (Number.isNaN(parseCount(values.lowStockThreshold))) errors.lowStockThreshold = 'Geçerli bir sayı girin.'
  if (isNew && Number.isNaN(parseCount(values.initialStock))) errors.initialStock = 'Geçerli bir sayı girin.'
  if (parseHighlights(values.highlights).length > 10) errors.highlights = 'En fazla 10 özellik girilebilir.'
  return errors
}

/** Doğrulamadan geçmiş değerleri API isteğine çevirir. */
export const toProductRequest = (values: ProductFormValues, isNew: boolean): ProductRequest => ({
  name: values.name.trim(),
  sku: values.sku.trim() || undefined,
  category: values.category,
  volume: values.volume,
  price: parseMoney(values.price),
  compareAtPrice: values.compareAtPrice.trim() ? parseMoney(values.compareAtPrice) : null,
  shortDescription: values.shortDescription.trim(),
  description: values.description.trim() || null,
  highlights: parseHighlights(values.highlights),
  featured: values.featured,
  lowStockThreshold: parseCount(values.lowStockThreshold),
  ...(isNew ? { initialStock: parseCount(values.initialStock) } : {}),
})
