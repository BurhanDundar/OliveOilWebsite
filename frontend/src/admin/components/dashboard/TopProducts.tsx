import type { TopProduct } from '../../types/dashboard'
import { formatMoney } from '../../utils/formatMoney'

export const TopProducts = ({ products }: { products: TopProduct[] }) =>
  products.length === 0 ? (
    <p className="admin-empty">Bu dönemde satış yok.</p>
  ) : (
    <table className="admin-table">
      <thead>
        <tr>
          <th>Ürün</th>
          <th className="admin-table__number">Adet</th>
          <th className="admin-table__number">Ciro</th>
        </tr>
      </thead>
      <tbody>
        {products.map((product) => (
          <tr key={product.productId}>
            <td>{product.name}</td>
            <td className="admin-table__number">{product.quantity}</td>
            <td className="admin-table__number">{formatMoney(product.revenue)}</td>
          </tr>
        ))}
      </tbody>
    </table>
  )
