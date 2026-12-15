import type { CategoryId, Product, SortOption, Volume } from '../types/product'

export interface ProductFilterState {
  categories: CategoryId[]
  volumes: Volume[]
  sort: SortOption
  query: string
}

const matchesQuery = (product: Product, query: string) =>
  `${product.name} ${product.volume}`.toLocaleLowerCase('tr').includes(query.trim().toLocaleLowerCase('tr'))

const sorters: Record<SortOption, (a: Product, b: Product) => number> = {
  recommended: () => 0,
  'price-asc': (a, b) => a.price - b.price,
  'price-desc': (a, b) => b.price - a.price,
  newest: (a, b) => b.createdAt.localeCompare(a.createdAt),
}

export const filterAndSortProducts = (products: Product[], filters: ProductFilterState): Product[] =>
  products
    .filter((product) => filters.categories.length === 0 || filters.categories.includes(product.category))
    .filter((product) => filters.volumes.length === 0 || filters.volumes.includes(product.volume))
    .filter((product) => matchesQuery(product, filters.query))
    .sort(sorters[filters.sort])
