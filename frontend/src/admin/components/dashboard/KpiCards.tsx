import type { Dashboard } from '../../types/dashboard'
import { formatMoney } from '../../utils/formatMoney'
import './KpiCards.css'

export const KpiCards = ({ data }: { data: Dashboard }) => {
  const cards = [
    { label: `Ciro (son ${data.days} gün)`, value: formatMoney(data.period.revenue) },
    { label: 'Sipariş', value: String(data.period.orders) },
    { label: 'Ortalama sepet', value: formatMoney(data.period.averageOrderValue) },
    { label: 'Bugün', value: `${formatMoney(data.today.revenue)} · ${data.today.orders} sipariş` },
  ]
  return (
    <ul className="kpi-cards">
      {cards.map(({ label, value }) => (
        <li key={label}>
          <span>{label}</span>
          <strong>{value}</strong>
        </li>
      ))}
    </ul>
  )
}
