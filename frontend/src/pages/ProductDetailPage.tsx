import { useParams } from 'react-router-dom'
import { ProductInfo } from '../components/products/ProductInfo'
import { ProductTabs } from '../components/products/ProductTabs'
import { Container } from '../components/ui/Container'
import { getProductBySlug } from '../data/products'
import { NotFoundPage } from './NotFoundPage'
import './ProductDetailPage.css'

export const ProductDetailPage = () => {
  const { slug = '' } = useParams()
  const product = getProductBySlug(slug)

  if (!product) return <NotFoundPage message="Aradığınız ürün bulunamadı." />

  return (
    <Container className="product-detail">
      <div className="product-detail__main">
        <img
          className="product-detail__image"
          src={product.image}
          alt={product.imageAlt}
          width={640}
          height={800}
        />
        <ProductInfo product={product} />
      </div>
      <ProductTabs product={product} />
      <img
        className="product-detail__banner"
        src="/images/branch-banner.svg"
        alt="Zeytin dalları ve uzaktaki tepeler (yer tutucu görsel)"
        loading="lazy"
      />
    </Container>
  )
}
