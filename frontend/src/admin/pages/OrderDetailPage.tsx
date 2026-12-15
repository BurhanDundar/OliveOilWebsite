import { Link, useParams } from 'react-router-dom'
import { formatDate } from '../../utils/formatDate'
import { getOrder } from '../api/adminOrderApi'
import { OrderPaymentsPanel } from '../components/orders/OrderPaymentsPanel'
import { OrderHistory } from '../components/orders/OrderHistory'
import { OrderNoteForm } from '../components/orders/OrderNoteForm'
import { OrderStatusForm } from '../components/orders/OrderStatusForm'
import { OrderCustomerPanel, OrderItemsPanel } from '../components/orders/OrderSummaryPanels'
import { OrderStatusBadge } from '../components/ui/OrderStatusBadge'
import { PageHeader } from '../components/ui/PageHeader'
import { useAdminResource } from '../hooks/useAdminResource'
import './ProductEditPage.css'

export const OrderDetailPage = () => {
  const { orderId = '' } = useParams()
  const { status, data: order, error, setData } = useAdminResource(() => getOrder(orderId), orderId)

  if (status === 'error') {
    return (
      <p role="alert">
        {error} <Link to="/admin/siparisler">Siparişlere dön</Link>
      </p>
    )
  }
  if (!order) return <p role="status">Yükleniyor…</p>

  return (
    <>
      <PageHeader
        title={`Sipariş #${order.code}`}
        description={`${formatDate(order.createdAt)} tarihinde oluşturuldu`}
        actions={
          <>
            <OrderStatusBadge status={order.status} />
            <Link to="/admin/siparisler">← Siparişlere dön</Link>
          </>
        }
      />
      <div className="product-edit">
        <div className="product-edit__side">
          <OrderItemsPanel order={order} />
          <OrderCustomerPanel order={order} />
          <OrderPaymentsPanel orderId={order.id} refreshKey={order.updatedAt} />
        </div>
        <div className="product-edit__side">
          {/* key: durum değişince form yeni izin verilen geçişlerle yeniden başlar */}
          <OrderStatusForm key={`${order.status}-${order.updatedAt}`} order={order} onChange={setData} />
          <OrderNoteForm key={order.updatedAt} order={order} onChange={setData} />
          <OrderHistory history={order.history} />
        </div>
      </div>
    </>
  )
}
