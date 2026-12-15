import { useRef, useState } from 'react'
import { getErrorMessage } from '../../../api/ApiError'
import { Button } from '../../../components/ui/Button'
import { useToast } from '../../../state/useToast'
import { deleteImage, reorderImages, updateImageAlt, uploadImage } from '../../api/adminProductApi'
import type { AdminProduct, ProductImage } from '../../types/adminProduct'
import { Panel } from '../ui/Panel'
import './ProductImages.css'

const MAX_IMAGES = 8
const MAX_BYTES = 5 * 1024 * 1024
const ACCEPTED_TYPES = 'image/jpeg,image/png,image/webp'

interface ProductImagesProps {
  product: AdminProduct
  onChange: (product: AdminProduct) => void
}

export const ProductImages = ({ product, onChange }: ProductImagesProps) => {
  const { showToast } = useToast()
  const fileInput = useRef<HTMLInputElement>(null)
  const [isBusy, setIsBusy] = useState(false)
  const [alts, setAlts] = useState<Record<string, string>>({})
  const images = product.images

  /** Her işlem güncel görsel listesini döner; ürünü yeniden yüklemeye gerek kalmaz. */
  const run = async (task: () => Promise<ProductImage[]>, successMessage: string) => {
    setIsBusy(true)
    try {
      onChange({ ...product, images: await task() })
      showToast(successMessage)
    } catch (error) {
      showToast(getErrorMessage(error), 'error')
    } finally {
      setIsBusy(false)
    }
  }

  const handleFiles = async (files: FileList | null) => {
    const file = files?.[0]
    if (fileInput.current) fileInput.current.value = ''
    if (!file) return
    if (file.size > MAX_BYTES) {
      showToast('Görsel en fazla 5 MB olabilir.', 'error')
      return
    }
    await run(() => uploadImage(product.id, file, product.name), 'Görsel yüklendi.')
  }

  const move = (index: number, offset: -1 | 1) => {
    const ids = images.map((image) => image.id)
    ;[ids[index], ids[index + offset]] = [ids[index + offset], ids[index]]
    return run(() => reorderImages(product.id, ids), 'Sıra güncellendi.')
  }

  const remove = (image: ProductImage) => {
    if (!window.confirm('Görsel silinsin mi?')) return
    return run(() => deleteImage(product.id, image.id), 'Görsel silindi.')
  }

  const saveAlt = (image: ProductImage) => {
    const alt = (alts[image.id] ?? image.alt).trim()
    if (!alt || alt === image.alt) return
    return run(() => updateImageAlt(product.id, image.id, alt), 'Alternatif metin kaydedildi.')
  }

  return (
    <Panel title="Görseller">
      <p className="product-images__hint">
        JPEG, PNG veya WebP · en fazla 5 MB · en fazla {MAX_IMAGES} görsel. İlk görsel ürünün ana görselidir.
      </p>
      <ul className="product-images__list">
        {images.map((image, index) => (
          <li key={image.id}>
            <img src={image.url} alt={image.alt} />
            <div className="product-images__body">
              {index === 0 && <strong>Ana görsel</strong>}
              <label htmlFor={`alt-${image.id}`}>Alternatif metin</label>
              <input
                id={`alt-${image.id}`}
                value={alts[image.id] ?? image.alt}
                maxLength={255}
                onChange={(event) => setAlts((current) => ({ ...current, [image.id]: event.target.value }))}
                onBlur={() => saveAlt(image)}
              />
              <div className="product-images__actions">
                <Button variant="outline" disabled={isBusy || index === 0} onClick={() => move(index, -1)}>
                  Yukarı
                </Button>
                <Button variant="outline" disabled={isBusy || index === images.length - 1} onClick={() => move(index, 1)}>
                  Aşağı
                </Button>
                <Button variant="outline" disabled={isBusy} onClick={() => remove(image)}>
                  Sil
                </Button>
              </div>
            </div>
          </li>
        ))}
      </ul>
      <input
        ref={fileInput}
        id="product-image-input"
        className="visually-hidden"
        type="file"
        accept={ACCEPTED_TYPES}
        onChange={(event) => handleFiles(event.target.files)}
      />
      <Button
        variant="outline"
        icon="plus"
        disabled={isBusy || images.length >= MAX_IMAGES}
        onClick={() => fileInput.current?.click()}
      >
        {isBusy ? 'İşleniyor…' : 'Görsel ekle'}
      </Button>
      {/* Gizli dosya girdisi için erişilebilir ad */}
      <label htmlFor="product-image-input" className="visually-hidden">
        Görsel dosyası seç
      </label>
    </Panel>
  )
}
