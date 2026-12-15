import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { ButtonLink } from '../../components/ui/Button'
import { searchProducts } from '../api/adminProductApi'
import { ProductListFilters } from '../components/products/ProductListFilters'
import { ProductTable } from '../components/products/ProductTable'
import { PageHeader } from '../components/ui/PageHeader'
import { Pagination } from '../components/ui/Pagination'
import { useAdminResource } from '../hooks/useAdminResource'
import { useDebouncedValue } from '../hooks/useDebouncedValue'
import type { ProductListQuery } from '../types/adminProduct'
import { readListQuery, writeListQuery } from '../utils/productListQuery'

/** Filtreler URL'de tutulur: sayfa yenilense, geri dönülse ya da bağlantı paylaşılsa aynı liste görünür. */
export const ProductsAdminPage = () => {
  const [params, setParams] = useSearchParams()
  const query = readListQuery(params)
  const [search, setSearch] = useState(query.q)
  const debouncedSearch = useDebouncedValue(search)
  const { status, data, error, reload } = useAdminResource(() => searchProducts(query), params.toString())

  const update = (patch: Partial<ProductListQuery>) =>
    setParams((current) => writeListQuery({ ...readListQuery(current), page: 0, ...patch }), { replace: true })

  useEffect(() => {
    setParams((current) => {
      const existing = readListQuery(current)
      return existing.q === debouncedSearch ? current : writeListQuery({ ...existing, q: debouncedSearch, page: 0 })
    }, { replace: true })
  }, [debouncedSearch, setParams])

  return (
    <>
      <PageHeader
        title="Ürünler"
        description="Fiyat, indirim, stok ve görselleri yönetin."
        actions={<ButtonLink to="/admin/urunler/yeni" icon="plus">Yeni ürün</ButtonLink>}
      />
      <ProductListFilters query={query} search={search} onSearchChange={setSearch} onChange={update} />
      {status === 'error' && (
        <p role="alert">
          {error} <button onClick={reload}>Tekrar dene</button>
        </p>
      )}
      {status === 'loading' && !data && <p role="status">Yükleniyor…</p>}
      {data && data.items.length === 0 && <p className="admin-empty">Filtrelere uyan ürün bulunamadı.</p>}
      {data && data.items.length > 0 && (
        <>
          <ProductTable products={data.items} />
          <Pagination
            page={data.page}
            totalPages={data.totalPages}
            totalItems={data.totalItems}
            onChange={(page) => update({ page })}
          />
        </>
      )}
    </>
  )
}
