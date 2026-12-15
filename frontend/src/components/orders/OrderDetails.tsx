import { orderStatusLabels } from '../../data/orderStatus'
import type { Order } from '../../types/order'
import { formatDate } from '../../utils/formatDate'
import { formatPrice } from '../../utils/formatPrice'
import './OrderDetails.css'

export const OrderDetails = ({ order }: { order: Order }) => {
  const { shippingAddress: address } = order

  return (
    <article className="order-details">
      <p className="order-details__meta">
        Sipariş tarihi: {formatDate(order.createdAt)} · Durum: {orderStatusLabels[order.status]}
      </p>
      {order.trackingNumber && (
        <p className="order-details__tracking">
          Kargo takip no: <strong>{order.trackingNumber}</strong>
        </p>
      )}
      <ul className="order-details__items">
        {order.items.map((item) => (
          <li key={item.productId}>
            <span>
              {item.productName} × {item.quantity}
            </span>
            <span>{formatPrice(item.lineTotal)}</span>
          </li>
        ))}
      </ul>
      <p className="order-details__total">
        <span>Toplam</span>
        <span>{formatPrice(order.total)}</span>
      </p>
      <address className="order-details__address">
        <strong>Teslimat adresi</strong>
        {address.fullName}
        <br />
        {address.addressLine}, {address.district} / {address.city} {address.postalCode}
        <br />
        {address.phone}
      </address>
    </article>
  )
}
