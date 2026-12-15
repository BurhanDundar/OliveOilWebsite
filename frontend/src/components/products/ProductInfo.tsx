import { useState } from 'react'
import { useAddToCart } from '../../state/useAddToCart'
import type { Product } from '../../types/product'
import { Button } from '../ui/Button'
import { Icon } from '../ui/Icon'
import { PriceTag } from './PriceTag'
import { QuantitySelector } from './QuantitySelector'
import './ProductInfo.css'

export const ProductInfo = ({ product }: { product: Product }) => {
  const [quantity, setQuantity] = useState(1)
  const addToCart = useAddToCart()

  return (
    <div className="product-info">
      <h1 className="product-info__name">{product.name}</h1>
      <p className="product-info__volume">{product.volume}</p>
      <p className="product-info__price">
        <PriceTag product={product} />
      </p>
      <p className="product-info__description">{product.shortDescription}</p>
      <ul className="product-info__highlights">
        {product.highlights.map((highlight) => (
          <li key={highlight}>
            <Icon name="check" size={16} />
            {highlight}
          </li>
        ))}
      </ul>
      <div className="product-info__actions">
        <QuantitySelector value={quantity} onChange={setQuantity} label="Adet" />
        <Button disabled={!product.inStock} onClick={() => addToCart(product, quantity)}>
          <Icon name="cart" size={16} />
          {product.inStock ? 'Sepete Ekle' : 'Tükendi'}
        </Button>
      </div>
    </div>
  )
}
