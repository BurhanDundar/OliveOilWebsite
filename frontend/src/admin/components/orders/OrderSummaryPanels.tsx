import { Link } from 'react-router-dom'
import type { AdminOrder } from '../../types/adminOrder'
import { formatMoney } from '../../utils/formatMoney'
import { Panel } from '../ui/Panel'
import './OrderSummaryPanels.css'

export const OrderItemsPanel = ({ order }: { order: AdminOrder }) => (
  <Panel title="Ürünler">
    <div className="admin-table-wrap">
      <table className="admin-table">
        <thead>
          <tr>
            <th>Ürün</th>
            <th className="admin-table__number">Birim fiyat</th>
            <th className="admin-table__number">Adet</th>
            <th className="admin-table__number">Toplam</th>
          </tr>
        </thead>
        <tbody>
          {order.items.map((item) => (
            <tr key={item.productId}>
              <td>
                <Link to={`/admin/urunler/${item.productId}`}>{item.productName}</Link>
              </td>
              <td className="admin-table__number">{formatMoney(item.unitPrice)}</td>
              <td className="admin-table__number">{item.quantity}</td>
              <td className="admin-table__number">{formatMoney(item.lineTotal)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
    <p className="order-total">
      <span>Genel toplam</span>
      <strong>{formatMoney(order.total)}</strong>
    </p>
  </Panel>
)

export const OrderCustomerPanel = ({ order }: { order: AdminOrder }) => {
  const address = order.shippingAddress
  return (
    <Panel title="Müşteri ve teslimat">
      <dl className="order-customer">
        <div>
          <dt>Hesap</dt>
          <dd>
            {order.customer ? `${order.customer.fullName} · ${order.customer.email}` : 'Bilinmiyor'}
          </dd>
        </div>
        <div>
          <dt>Teslimat adı</dt>
          <dd>{address.fullName}</dd>
        </div>
        <div>
          <dt>Telefon</dt>
          <dd>
            <a href={`tel:${address.phone.replace(/\s/g, '')}`}>{address.phone}</a>
          </dd>
        </div>
        <div>
          <dt>Adres</dt>
          <dd>
            {address.addressLine}, {address.district} / {address.city} {address.postalCode}
          </dd>
        </div>
        {order.trackingNumber && (
          <div>
            <dt>Kargo takip no</dt>
            <dd>{order.trackingNumber}</dd>
          </div>
        )}
      </dl>
    </Panel>
  )
}
