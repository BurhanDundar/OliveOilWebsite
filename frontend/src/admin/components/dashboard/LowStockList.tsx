import { Link } from 'react-router-dom'
import type { LowStockProduct } from '../../types/dashboard'
import { Badge } from '../ui/Badge'

export const LowStockList = ({ products }: { products: LowStockProduct[] }) =>
  products.length === 0 ? (
    <p className="admin-empty">Tüm ürünlerin stoğu yeterli.</p>
  ) : (
    <table className="admin-table">
      <thead>
        <tr>
          <th>Ürün</th>
          <th>SKU</th>
          <th className="admin-table__number">Stok</th>
        </tr>
      </thead>
      <tbody>
        {products.map((product) => (
          <tr key={product.productId}>
            <td>
              <Link to={`/admin/urunler/${product.productId}`}>{product.name}</Link>
            </td>
            <td>{product.sku}</td>
            <td className="admin-table__number">
              <Badge tone={product.stockQuantity === 0 ? 'danger' : 'warning'}>{String(product.stockQuantity)}</Badge>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  )
