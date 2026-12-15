import { useProducts } from '../../state/useProducts'
import { ProductGrid } from '../products/ProductGrid'
import { CatalogGate } from '../ui/CatalogGate'
import { Container } from '../ui/Container'
import { SectionHeading } from '../ui/SectionHeading'
import './FeaturedProducts.css'

const FeaturedGrid = () => {
  const { products } = useProducts()
  return <ProductGrid products={products.filter((product) => product.featured)} />
}

export const FeaturedProducts = () => (
  <section className="featured-products">
    <Container>
      <SectionHeading title="Öne Çıkan Ürünler" action={{ label: 'Tüm Ürünler', to: '/products' }} />
      <CatalogGate>
        <FeaturedGrid />
      </CatalogGate>
    </Container>
  </section>
)
