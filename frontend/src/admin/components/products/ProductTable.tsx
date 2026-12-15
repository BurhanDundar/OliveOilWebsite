import { Link } from 'react-router-dom'
import type { AdminProduct } from '../../types/adminProduct'
import { formatMoney } from '../../utils/formatMoney'
import { Badge } from '../ui/Badge'
import { productStatusLabels, stockStateLabels } from '../ui/statusLabels'
import './ProductTable.css'

export const ProductTable = ({ products }: { products: AdminProduct[] }) => (
  <div className="admin-table-wrap">
    <table className="admin-table">
      <thead>
        <tr>
          <th>Ürün</th>
          <th>SKU</th>
          <th>Durum</th>
          <th className="admin-table__number">Fiyat</th>
          <th className="admin-table__number">Stok</th>
        </tr>
      </thead>
      <tbody>
        {products.map((product) => {
          const status = productStatusLabels[product.status]
          const stock = stockStateLabels[product.stockState]
          const image = product.images[0]
          return (
            <tr key={product.id}>
              <td>
                <Link to={`/admin/urunler/${product.id}`} className="product-table__name">
                  {image ? <img src={image.url} alt="" width="40" height="40" /> : <span className="product-table__placeholder" />}
                  <span>
                    {product.name}
                    <small>{product.volume}</small>
                  </span>
                </Link>
              </td>
              <td>{product.sku}</td>
              <td>
                <Badge tone={status.tone}>{status.label}</Badge>
              </td>
              <td className="admin-table__number">
                {product.compareAtPrice !== null && <s className="product-table__old-price">{formatMoney(product.compareAtPrice)}</s>}
                {formatMoney(product.price)}
              </td>
              <td className="admin-table__number">
                {product.stockQuantity} <Badge tone={stock.tone}>{stock.label}</Badge>
              </td>
            </tr>
          )
        })}
      </tbody>
    </table>
  </div>
)
