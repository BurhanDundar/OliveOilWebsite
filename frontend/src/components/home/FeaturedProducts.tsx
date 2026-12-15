import { getFeaturedProducts } from '../../data/products'
import { ProductGrid } from '../products/ProductGrid'
import { Container } from '../ui/Container'
import { SectionHeading } from '../ui/SectionHeading'
import './FeaturedProducts.css'

export const FeaturedProducts = () => (
  <section className="featured-products">
    <Container>
      <SectionHeading title="Öne Çıkan Ürünler" action={{ label: 'Tüm Ürünler', to: '/products' }} />
      <ProductGrid products={getFeaturedProducts()} />
    </Container>
  </section>
)
