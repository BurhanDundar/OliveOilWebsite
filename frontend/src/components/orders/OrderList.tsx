import { Link } from 'react-router-dom'
import { orderStatusLabels } from '../../data/orderStatus'
import type { Order } from '../../types/order'
import { formatDate } from '../../utils/formatDate'
import { formatPrice } from '../../utils/formatPrice'
import './OrderList.css'

export const OrderList = ({ orders }: { orders: Order[] }) => (
  <ul className="order-list">
    {orders.map((order) => (
      <li key={order.id}>
        <Link to={`/siparisler/${order.id}`}>
          <span>{formatDate(order.createdAt)}</span>
          <span>{orderStatusLabels[order.status]}</span>
          <strong>{formatPrice(order.total)}</strong>
        </Link>
      </li>
    ))}
  </ul>
)
