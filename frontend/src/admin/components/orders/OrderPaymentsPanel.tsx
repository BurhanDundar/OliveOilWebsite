import { formatDate } from '../../../utils/formatDate'
import { fetchOrderPayments, type AdminPayment } from '../../api/adminPaymentApi'
import { useAdminResource } from '../../hooks/useAdminResource'
import { formatMoney } from '../../utils/formatMoney'
import { Badge, type BadgeTone } from '../ui/Badge'
import { Panel } from '../ui/Panel'

const statusLabels: Record<AdminPayment['status'], { label: string; tone: BadgeTone }> = {
  INITIATED: { label: 'Bekliyor', tone: 'warning' },
  SUCCEEDED: { label: 'Başarılı', tone: 'success' },
  FAILED: { label: 'Başarısız', tone: 'neutral' },
  REVIEW_REQUIRED: { label: 'İnceleme gerekli', tone: 'danger' },
}

/** Siparişin ödeme denemeleri. "İnceleme gerekli", para alındığı halde siparişin ödenemediği durumdur (iade gerekebilir). */
export const OrderPaymentsPanel = ({ orderId, refreshKey }: { orderId: string; refreshKey: string }) => {
  const { data, status } = useAdminResource(() => fetchOrderPayments(orderId), `${orderId}:${refreshKey}`)

  return (
    <Panel title="Ödemeler">
      {status === 'loading' && !data && <p role="status">Yükleniyor…</p>}
      {data && data.length === 0 && <p className="admin-empty">Henüz ödeme denemesi yok.</p>}
      {data && data.length > 0 && (
        <div className="admin-table-wrap">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Tarih</th>
                <th>Sağlayıcı</th>
                <th>Durum</th>
                <th className="admin-table__number">Tutar</th>
              </tr>
            </thead>
            <tbody>
              {data.map((payment) => {
                const state = statusLabels[payment.status]
                return (
                  <tr key={payment.id}>
                    <td>{formatDate(payment.createdAt)}</td>
                    <td>{payment.provider}</td>
                    <td>
                      <Badge tone={state.tone}>{state.label}</Badge>
                      {payment.failureReason && <small className="admin-table__sub">{payment.failureReason}</small>}
                    </td>
                    <td className="admin-table__number">{formatMoney(payment.amount)}</td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      )}
    </Panel>
  )
}
