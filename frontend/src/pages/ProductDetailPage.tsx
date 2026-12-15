import { useParams } from 'react-router-dom'
import { ProductGallery } from '../components/products/ProductGallery'
import { ProductInfo } from '../components/products/ProductInfo'
import { ProductTabs } from '../components/products/ProductTabs'
import { Container } from '../components/ui/Container'
import { CatalogGate } from '../components/ui/CatalogGate'
import { useProducts } from '../state/useProducts'
import { NotFoundPage } from './NotFoundPage'
import './ProductDetailPage.css'

const ProductDetail = ({ slug }: { slug: string }) => {
  const { products } = useProducts()
  const product = products.find((candidate) => candidate.slug === slug)

  if (!product) return <NotFoundPage message="Aradığınız ürün bulunamadı." />

  return (
    <>
      <div className="product-detail__main">
        <ProductGallery key={product.id} product={product} />
        <ProductInfo product={product} />
      </div>
      <ProductTabs product={product} />
      <img
        className="product-detail__banner"
        src="/images/branch-banner.svg"
        alt="Zeytin dalları ve uzaktaki tepeler (yer tutucu görsel)"
        loading="lazy"
      />
    </>
  )
}

export const ProductDetailPage = () => {
  const { slug = '' } = useParams()

  return (
    <Container className="product-detail">
      <CatalogGate>
        <ProductDetail slug={slug} />
      </CatalogGate>
    </Container>
  )
}
