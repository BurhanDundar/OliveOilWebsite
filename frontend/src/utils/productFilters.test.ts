import { describe, expect, it } from 'vitest'
import type { Product } from '../types/product'
import { filterAndSortProducts, type ProductFilterState } from './productFilters'

const product = (overrides: Partial<Product>): Product => ({
  id: 'id',
  slug: 'slug',
  name: 'Zeytinyağı',
  category: 'naturel-sizma',
  volume: '750 ml',
  price: 100,
  oldPrice: null,
  discountPercent: 0,
  inStock: true,
  image: '',
  images: [],
  imageAlt: '',
  shortDescription: '',
  highlights: [],
  featured: false,
  createdAt: '2026-01-01T00:00:00Z',
  ...overrides,
})

const catalog = [
  product({ id: '1', name: 'Naturel Sızma', category: 'naturel-sizma', volume: '750 ml', price: 749, createdAt: '2026-03-01T00:00:00Z' }),
  product({ id: '2', name: 'Organik', category: 'organik', volume: '5 L', price: 3299, createdAt: '2026-05-20T00:00:00Z' }),
  product({ id: '3', name: 'Organik', category: 'organik', volume: '750 ml', price: 799, createdAt: '2026-02-15T00:00:00Z' }),
]

const noFilters: ProductFilterState = { categories: [], volumes: [], sort: 'recommended', query: '' }
const ids = (products: Product[]) => products.map((item) => item.id)

describe('filterAndSortProducts', () => {
  it('returns everything in original order when nothing is selected', () => {
    expect(ids(filterAndSortProducts(catalog, noFilters))).toEqual(['1', '2', '3'])
  })

  it('filters by category and volume together', () => {
    const result = filterAndSortProducts(catalog, { ...noFilters, categories: ['organik'], volumes: ['750 ml'] })
    expect(ids(result)).toEqual(['3'])
  })

  it('matches the search query case-insensitively with Turkish locale', () => {
    expect(ids(filterAndSortProducts(catalog, { ...noFilters, query: 'ORGANİK' }))).toEqual(['2', '3'])
  })

  it('sorts by price both directions', () => {
    expect(ids(filterAndSortProducts(catalog, { ...noFilters, sort: 'price-asc' }))).toEqual(['1', '3', '2'])
    expect(ids(filterAndSortProducts(catalog, { ...noFilters, sort: 'price-desc' }))).toEqual(['2', '3', '1'])
  })

  it('sorts newest first', () => {
    expect(ids(filterAndSortProducts(catalog, { ...noFilters, sort: 'newest' }))).toEqual(['2', '1', '3'])
  })

  it('does not mutate the input array', () => {
    filterAndSortProducts(catalog, { ...noFilters, sort: 'price-desc' })
    expect(ids(catalog)).toEqual(['1', '2', '3'])
  })
})
