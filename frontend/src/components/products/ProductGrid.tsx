import type { Product } from '../../types/product'
import { ProductCard } from './ProductCard'
import './ProductGrid.css'

interface ProductGridProps {
  products: Product[]
  /** Dar kolonlarda (filtre yanında) bir kolon eksik gösterilir. */
  variant?: 'wide' | 'with-sidebar'
}

export const ProductGrid = ({ products, variant = 'wide' }: ProductGridProps) => (
  <ul className={`product-grid product-grid--${variant}`}>
    {products.map((product) => (
      <li key={product.id}>
        <ProductCard product={product} />
      </li>
    ))}
  </ul>
)
