import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { fetchProducts } from '../api/productApi'
import { ProductsContext, type ProductsContextValue } from './productsContext'

type CatalogState = Pick<ProductsContextValue, 'status' | 'products'>

/** Katalog küçük olduğu için uygulama açılırken bir kez yüklenir; filtreleme tarayıcıda yapılır. */
export const ProductsProvider = ({ children }: { children: ReactNode }) => {
  const [catalog, setCatalog] = useState<CatalogState>({ status: 'loading', products: [] })

  const load = useCallback(() => {
    fetchProducts()
      .then((products) => setCatalog({ status: 'ready', products }))
      .catch(() => setCatalog({ status: 'error', products: [] }))
  }, [])

  const reload = useCallback(() => {
    setCatalog({ status: 'loading', products: [] })
    load()
  }, [load])

  useEffect(load, [load])

  const value = useMemo<ProductsContextValue>(() => ({ ...catalog, reload }), [catalog, reload])
  return <ProductsContext value={value}>{children}</ProductsContext>
}
