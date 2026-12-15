import type { Product } from '../types/product'
import { apiRequest } from './httpClient'

export const fetchProducts = () => apiRequest<Product[]>('/api/v1/products')
