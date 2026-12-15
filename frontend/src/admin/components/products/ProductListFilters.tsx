import { FormField } from '../../../components/auth/FormField'
import { categories } from '../../../data/catalogOptions'
import type { ProductListQuery } from '../../types/adminProduct'
import { SelectField } from '../ui/Fields'
import './ProductListFilters.css'

interface ProductListFiltersProps {
  query: ProductListQuery
  search: string
  onSearchChange: (value: string) => void
  onChange: (patch: Partial<ProductListQuery>) => void
}

export const ProductListFilters = ({ query, search, onSearchChange, onChange }: ProductListFiltersProps) => (
  <form className="product-list-filters" role="search" onSubmit={(event) => event.preventDefault()}>
    <FormField
      id="product-search"
      label="Ara"
      type="search"
      placeholder="Ürün adı, SKU…"
      value={search}
      onChange={(event) => onSearchChange(event.target.value)}
    />
    <SelectField
      id="product-status"
      label="Durum"
      value={query.status}
      onChange={(event) => onChange({ status: event.target.value as ProductListQuery['status'] })}
    >
      <option value="">Tümü</option>
      <option value="ACTIVE">Yayında</option>
      <option value="DRAFT">Taslak</option>
      <option value="ARCHIVED">Arşiv</option>
    </SelectField>
    <SelectField
      id="product-category"
      label="Kategori"
      value={query.category}
      onChange={(event) => onChange({ category: event.target.value as ProductListQuery['category'] })}
    >
      <option value="">Tümü</option>
      {categories.map(({ id, label }) => (
        <option key={id} value={id}>
          {label}
        </option>
      ))}
    </SelectField>
    <SelectField
      id="product-stock"
      label="Stok"
      value={query.stock}
      onChange={(event) => onChange({ stock: event.target.value as ProductListQuery['stock'] })}
    >
      <option value="">Tümü</option>
      <option value="LOW">Azalan</option>
      <option value="OUT">Tükenen</option>
    </SelectField>
    <SelectField id="product-sort" label="Sırala" value={query.sort} onChange={(event) => onChange({ sort: event.target.value })}>
      <option value="updated-desc">Son güncellenen</option>
      <option value="created-desc">En yeni</option>
      <option value="name-asc">Ada göre</option>
      <option value="price-asc">Fiyat (artan)</option>
      <option value="price-desc">Fiyat (azalan)</option>
      <option value="stock-asc">Stok (az → çok)</option>
      <option value="stock-desc">Stok (çok → az)</option>
    </SelectField>
  </form>
)
