import { Link, useNavigate, useParams } from 'react-router-dom'
import { getProduct, createProduct, updateProduct } from '../api/adminProductApi'
import { useToast } from '../../state/useToast'
import { ProductForm } from '../components/products/ProductForm'
import { ProductImages } from '../components/products/ProductImages'
import { ProductStatusActions } from '../components/products/ProductStatusActions'
import { ProductStock } from '../components/products/ProductStock'
import { PageHeader } from '../components/ui/PageHeader'
import { useAdminResource } from '../hooks/useAdminResource'
import type { ProductRequest } from '../types/adminProduct'
import './ProductEditPage.css'

const NEW_PRODUCT = 'yeni'

export const ProductEditPage = () => {
  const { productId = NEW_PRODUCT } = useParams()
  return productId === NEW_PRODUCT ? <NewProduct /> : <ExistingProduct key={productId} productId={productId} />
}

const NewProduct = () => {
  const navigate = useNavigate()
  const { showToast } = useToast()

  const create = async (request: ProductRequest) => {
    const created = await createProduct(request)
    showToast('Ürün taslak olarak oluşturuldu. Görsel ekleyip yayınlayabilirsiniz.')
    navigate(`/admin/urunler/${created.id}`, { replace: true })
  }

  return (
    <>
      <PageHeader title="Yeni ürün" actions={<Link to="/admin/urunler">← Ürünlere dön</Link>} />
      <div className="product-edit">
        <ProductForm onSubmit={create} />
      </div>
    </>
  )
}

const ExistingProduct = ({ productId }: { productId: string }) => {
  const { showToast } = useToast()
  const { status, data: product, error, reload, setData } = useAdminResource(() => getProduct(productId), productId)

  if (status === 'error') {
    return (
      <p role="alert">
        {error} <Link to="/admin/urunler">Ürünlere dön</Link>
      </p>
    )
  }
  if (!product) return <p role="status">Yükleniyor…</p>

  const save = async (request: ProductRequest) => {
    setData(await updateProduct(product.id, request))
    showToast('Ürün kaydedildi.')
  }

  return (
    <>
      <PageHeader
        title={product.name}
        description={`SKU: ${product.sku}`}
        actions={
          <>
            <Link to="/admin/urunler">← Ürünlere dön</Link>
            {product.status === 'ACTIVE' && <Link to={`/products/${product.slug}`}>Mağazada gör</Link>}
            <button onClick={reload}>Yenile</button>
          </>
        }
      />
      <div className="product-edit">
        <div className="product-edit__main">
          {/* key: kayıt sonrası formu sunucudaki değerlerle yeniden başlatır */}
          <ProductForm key={product.updatedAt} product={product} onSubmit={save} />
        </div>
        <div className="product-edit__side">
          <ProductStatusActions product={product} onChange={setData} />
          <ProductImages product={product} onChange={setData} />
          <ProductStock product={product} onChange={setData} />
        </div>
      </div>
    </>
  )
}
