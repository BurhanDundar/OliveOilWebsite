import { useSearchParams } from 'react-router-dom'
import { ProductFilters } from '../components/products/ProductFilters'
import { ProductGrid } from '../components/products/ProductGrid'
import { ProductSort } from '../components/products/ProductSort'
import { Button } from '../components/ui/Button'
import { CatalogGate } from '../components/ui/CatalogGate'
import { Container } from '../components/ui/Container'
import { PageHero } from '../components/ui/PageHero'
import { useProducts } from '../state/useProducts'
import { useProductFilters } from '../hooks/useProductFilters'
import { filterAndSortProducts } from '../utils/productFilters'
import './ProductsPage.css'

export const ProductsPage = () => {
  const [searchParams, setSearchParams] = useSearchParams()
  const query = searchParams.get('q') ?? ''
  const filters = useProductFilters()
  const { products } = useProducts()

  const visibleProducts = filterAndSortProducts(products, {
    categories: filters.categories,
    volumes: filters.volumes,
    sort: filters.sort,
    query,
  })
  const resetAll = () => {
    filters.reset()
    setSearchParams({})
  }

  return (
    <>
      <PageHero
        title="Ürünler"
        description="Doğallığıyla öne çıkan zeytinyağlarımızı keşfedin."
        image="/images/olives-bowl.svg"
        imageAlt="Ahşap kasede zeytinler (yer tutucu görsel)"
      />
      <Container className="products-page">
        <ProductFilters
          selectedCategories={filters.categories}
          selectedVolumes={filters.volumes}
          hasActiveFilters={filters.hasActiveFilters}
          onToggleCategory={filters.toggleCategory}
          onToggleVolume={filters.toggleVolume}
          onReset={filters.reset}
        />
        <CatalogGate>
          <section aria-label="Ürün listesi">
            <div className="products-page__toolbar">
              <p aria-live="polite">
                {query && <>“{query}” için </>}
                {visibleProducts.length} ürün bulundu
              </p>
              <ProductSort value={filters.sort} onChange={filters.setSort} />
            </div>
            {visibleProducts.length > 0 ? (
              <ProductGrid products={visibleProducts} variant="with-sidebar" />
            ) : (
              <div className="products-page__empty">
                <p>Seçtiğiniz kriterlere uygun ürün bulunamadı.</p>
                <Button variant="outline" onClick={resetAll}>
                  Filtreleri Temizle
                </Button>
              </div>
            )}
          </section>
        </CatalogGate>
      </Container>
    </>
  )
}
