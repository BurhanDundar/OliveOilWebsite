import { sortOptions } from '../../data/catalogOptions'
import type { SortOption } from '../../types/product'
import './ProductSort.css'

interface ProductSortProps {
  value: SortOption
  onChange: (value: SortOption) => void
}

export const ProductSort = ({ value, onChange }: ProductSortProps) => (
  <div className="product-sort">
    <label htmlFor="product-sort">Sırala:</label>
    <select id="product-sort" value={value} onChange={(event) => onChange(event.target.value as SortOption)}>
      {sortOptions.map((option) => (
        <option key={option.value} value={option.value}>
          {option.label}
        </option>
      ))}
    </select>
  </div>
)
