import { apiRequest } from '../../api/httpClient'
import type {
  AdminProduct,
  ProductImage,
  ProductListQuery,
  ProductRequest,
  ProductStatus,
  StockMovement,
} from '../types/adminProduct'
import type { PageResponse } from '../types/page'
import { toQueryString } from './query'

const BASE = '/api/v1/admin/products'
const PAGE_SIZE = 20

export const searchProducts = ({ q, status, category, stock, sort, page }: ProductListQuery) =>
  apiRequest<PageResponse<AdminProduct>>(
    `${BASE}?${toQueryString({ q: q.trim(), status, category, stock, sort, page, size: PAGE_SIZE })}`,
  )

export const getProduct = (id: string) => apiRequest<AdminProduct>(`${BASE}/${id}`)

export const createProduct = (request: ProductRequest) =>
  apiRequest<AdminProduct>(BASE, { method: 'POST', body: request })

export const updateProduct = (id: string, request: ProductRequest) =>
  apiRequest<AdminProduct>(`${BASE}/${id}`, { method: 'PUT', body: request })

export const changeProductStatus = (id: string, status: ProductStatus) =>
  apiRequest<AdminProduct>(`${BASE}/${id}/status`, { method: 'PATCH', body: { status } })

export const adjustStock = (id: string, delta: number, note: string) =>
  apiRequest<AdminProduct>(`${BASE}/${id}/stock-adjustments`, { method: 'POST', body: { delta, note: note || null } })

export const fetchStockMovements = (id: string, page = 0) =>
  apiRequest<PageResponse<StockMovement>>(`${BASE}/${id}/stock-movements?page=${page}&size=10`)

export const uploadImage = (id: string, file: File, alt: string) => {
  const form = new FormData()
  form.append('file', file)
  if (alt.trim()) form.append('alt', alt.trim())
  return apiRequest<ProductImage[]>(`${BASE}/${id}/images`, { method: 'POST', body: form })
}

export const reorderImages = (id: string, imageIds: string[]) =>
  apiRequest<ProductImage[]>(`${BASE}/${id}/images/order`, { method: 'PUT', body: { imageIds } })

export const updateImageAlt = (id: string, imageId: string, alt: string) =>
  apiRequest<ProductImage[]>(`${BASE}/${id}/images/${imageId}`, { method: 'PATCH', body: { alt } })

export const deleteImage = (id: string, imageId: string) =>
  apiRequest<ProductImage[]>(`${BASE}/${id}/images/${imageId}`, { method: 'DELETE' })
