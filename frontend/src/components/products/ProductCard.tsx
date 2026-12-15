import { Link } from 'react-router-dom'
import { getCategoryLabel } from '../../data/catalogOptions'
import { useAddToCart } from '../../state/useAddToCart'
import type { Product } from '../../types/product'
import { PriceTag } from './PriceTag'
import { Icon } from '../ui/Icon'
import './ProductCard.css'

export const ProductCard = ({ product }: { product: Product }) => {
  const addToCart = useAddToCart()
  const productPath = `/products/${product.slug}`

  return (
    <article className="product-card">
      <Link to={productPath} className="product-card__media" tabIndex={-1} aria-hidden="true">
        <img src={product.image} alt="" loading="lazy" width={640} height={800} />
        {!product.inStock && <span className="product-card__sold-out">Tükendi</span>}
      </Link>
      <div className="product-card__body">
        <p className="product-card__category">{getCategoryLabel(product.category)}</p>
        <h3 className="product-card__name">
          <Link to={productPath}>{product.name}</Link>
        </h3>
        <p className="product-card__volume">{product.volume}</p>
        <div className="product-card__footer">
          <PriceTag product={product} className="product-card__price" />
          <button
            type="button"
            className="product-card__add"
            aria-label={`${product.name} ${product.volume} sepete ekle`}
            disabled={!product.inStock}
            onClick={() => addToCart(product)}
          >
            <Icon name="cart" size={16} />
          </button>
        </div>
      </div>
    </article>
  )
}
