import { useState } from 'react'
import { categories, volumes } from '../../data/catalogOptions'
import { useProducts } from '../../state/useProducts'
import type { CategoryId, Volume } from '../../types/product'
import { Button } from '../ui/Button'
import { FilterGroup } from './FilterGroup'
import './ProductFilters.css'

interface ProductFiltersProps {
  selectedCategories: CategoryId[]
  selectedVolumes: Volume[]
  hasActiveFilters: boolean
  onToggleCategory: (id: CategoryId) => void
  onToggleVolume: (volume: Volume) => void
  onReset: () => void
}

/** Masaüstünde sabit kolon; küçük ekranlarda açılır/kapanır panel. */
export const ProductFilters = ({
  selectedCategories,
  selectedVolumes,
  hasActiveFilters,
  onToggleCategory,
  onToggleVolume,
  onReset,
}: ProductFiltersProps) => {
  const [isOpen, setIsOpen] = useState(false)
  const { products } = useProducts()

  return (
    <aside className="product-filters" aria-label="Filtreler">
      <button
        type="button"
        className="product-filters__toggle"
        aria-expanded={isOpen}
        aria-controls="product-filters-panel"
        onClick={() => setIsOpen((open) => !open)}
      >
        Filtrele{hasActiveFilters && ' •'}
      </button>
      <div id="product-filters-panel" className={`product-filters__panel${isOpen ? ' is-open' : ''}`}>
        <FilterGroup
          title="Kategori"
          options={categories.map(({ id, label }) => ({
            value: id,
            label,
            checked: selectedCategories.includes(id),
          }))}
          onToggle={(value) => onToggleCategory(value as CategoryId)}
        />
        <FilterGroup
          title="Hacim"
          options={volumes.map((volume) => ({
            value: volume,
            label: volume,
            checked: selectedVolumes.includes(volume),
            disabled: !products.some((product) => product.volume === volume),
          }))}
          onToggle={(value) => onToggleVolume(value as Volume)}
        />
        <Button variant="outline" disabled={!hasActiveFilters} onClick={onReset}>
          Filtreleri Temizle
        </Button>
      </div>
    </aside>
  )
}
