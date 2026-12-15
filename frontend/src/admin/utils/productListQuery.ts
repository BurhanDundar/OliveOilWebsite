import type { CategoryId } from '../../types/product'
import type { ProductListQuery, ProductStatus, StockFilter } from '../types/adminProduct'

export const defaultSort = 'updated-desc'

const pick = <T extends string>(value: string | null, allowed: readonly T[]): T | '' =>
  allowed.includes(value as T) ? (value as T) : ''

/** URL parametrelerinden liste sorgusu kurar; bilinmeyen değerler yok sayılır (URL'ye güvenilmez). */
export const readListQuery = (params: URLSearchParams): ProductListQuery => {
  const page = Number(params.get('page'))
  return {
    q: params.get('q') ?? '',
    status: pick<ProductStatus>(params.get('status'), ['ACTIVE', 'DRAFT', 'ARCHIVED']),
    category: pick<CategoryId>(params.get('category'), ['naturel-sizma', 'organik', 'erken-hasat']),
    stock: pick<StockFilter>(params.get('stock'), ['LOW', 'OUT']),
    sort: params.get('sort') ?? defaultSort,
    page: Number.isInteger(page) && page > 0 ? page : 0,
  }
}

/** Boş ve varsayılan değerler URL'de yer almaz; adres temiz kalır. */
export const writeListQuery = (query: ProductListQuery) => {
  const params = new URLSearchParams()
  if (query.q.trim()) params.set('q', query.q.trim())
  if (query.status) params.set('status', query.status)
  if (query.category) params.set('category', query.category)
  if (query.stock) params.set('stock', query.stock)
  if (query.sort !== defaultSort) params.set('sort', query.sort)
  if (query.page > 0) params.set('page', String(query.page))
  return params
}
