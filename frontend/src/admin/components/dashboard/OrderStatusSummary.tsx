import { Link } from 'react-router-dom'
import { orderStatusLabels } from '../../../data/orderStatus'
import type { OrderStatus } from '../../../types/order'
import './OrderStatusSummary.css'

export const OrderStatusSummary = ({ counts }: { counts: Record<OrderStatus, number> }) => (
  <ul className="order-status-summary">
    {(Object.keys(orderStatusLabels) as OrderStatus[]).map((status) => (
      <li key={status}>
        <Link to={`/admin/siparisler?status=${status}`}>{orderStatusLabels[status]}</Link>
        <strong>{counts[status] ?? 0}</strong>
      </li>
    ))}
  </ul>
)
