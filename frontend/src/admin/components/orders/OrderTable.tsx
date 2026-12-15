import { Link } from 'react-router-dom'
import { formatDate } from '../../../utils/formatDate'
import type { AdminOrderSummary } from '../../types/adminOrder'
import { formatMoney } from '../../utils/formatMoney'
import { OrderStatusBadge } from '../ui/OrderStatusBadge'

export const OrderTable = ({ orders }: { orders: AdminOrderSummary[] }) => (
  <div className="admin-table-wrap">
    <table className="admin-table">
      <thead>
        <tr>
          <th>Sipariş</th>
          <th>Tarih</th>
          <th>Müşteri</th>
          <th>Şehir</th>
          <th>Durum</th>
          <th className="admin-table__number">Adet</th>
          <th className="admin-table__number">Tutar</th>
        </tr>
      </thead>
      <tbody>
        {orders.map((order) => (
          <tr key={order.id}>
            <td>
              <Link to={`/admin/siparisler/${order.id}`}>#{order.code}</Link>
            </td>
            <td>{formatDate(order.createdAt)}</td>
            <td>
              {order.customerName}
              {order.customerEmail && <small className="admin-table__sub">{order.customerEmail}</small>}
            </td>
            <td>{order.shippingCity}</td>
            <td>
              <OrderStatusBadge status={order.status} />
            </td>
            <td className="admin-table__number">{order.itemCount}</td>
            <td className="admin-table__number">{formatMoney(order.total)}</td>
          </tr>
        ))}
      </tbody>
    </table>
  </div>
)
