import { useState } from 'react'
import type { CategoryId, SortOption, Volume } from '../types/product'

const toggleItem = <T,>(items: T[], item: T): T[] =>
  items.includes(item) ? items.filter((current) => current !== item) : [...items, item]

export const useProductFilters = () => {
  const [categories, setCategories] = useState<CategoryId[]>([])
  const [volumes, setVolumes] = useState<Volume[]>([])
  const [sort, setSort] = useState<SortOption>('recommended')

  const reset = () => {
    setCategories([])
    setVolumes([])
  }

  return {
    categories,
    volumes,
    sort,
    hasActiveFilters: categories.length > 0 || volumes.length > 0,
    toggleCategory: (id: CategoryId) => setCategories((current) => toggleItem(current, id)),
    toggleVolume: (volume: Volume) => setVolumes((current) => toggleItem(current, volume)),
    setSort,
    reset,
  }
}
