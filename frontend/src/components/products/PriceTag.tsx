import type { Product } from '../../types/product'
import { formatPrice } from '../../utils/formatPrice'
import './PriceTag.css'

/** Güncel fiyat; indirimli üründe üstü çizili eski fiyat ve yüzde rozeti de gösterilir. */
export const PriceTag = ({ product, className = '' }: { product: Product; className?: string }) => (
  <span className={`price-tag ${className}`.trim()}>
    <span className="price-tag__current">{formatPrice(product.price)}</span>
    {product.oldPrice !== null && (
      <>
        <s className="price-tag__old">
          <span className="visually-hidden">Eski fiyat: </span>
          {formatPrice(product.oldPrice)}
        </s>
        <span className="price-tag__discount">%{product.discountPercent} indirim</span>
      </>
    )}
  </span>
)
