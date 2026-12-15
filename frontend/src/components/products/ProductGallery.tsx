import { useState } from 'react'
import type { Product, ProductImage } from '../../types/product'
import './ProductGallery.css'

/** Ürün görselleri: büyük görsel + küçük resim şeridi. Tek görselde şerit gösterilmez. */
export const ProductGallery = ({ product }: { product: Product }) => {
  const [selectedId, setSelectedId] = useState<string | null>(null)

  // Çoklu görsel yoksa (ör. eski veri) ana görsel tek öğelik galeri gibi gösterilir.
  const images: ProductImage[] =
    product.images.length > 0 ? product.images : [{ id: 'main', url: product.image, alt: product.imageAlt, position: 0 }]
  const selected = images.find((image) => image.id === selectedId) ?? images[0]

  return (
    <div className="product-gallery">
      <img className="product-gallery__main" src={selected.url} alt={selected.alt} width={640} height={800} />
      {images.length > 1 && (
        <ul className="product-gallery__thumbs" aria-label="Ürün görselleri">
          {images.map((image, index) => (
            <li key={image.id}>
              <button
                type="button"
                aria-label={`Görsel ${index + 1} / ${images.length}`}
                aria-pressed={image.id === selected.id}
                onClick={() => setSelectedId(image.id)}
              >
                <img src={image.url} alt="" width={80} height={100} loading="lazy" />
              </button>
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}
