import type { CSSProperties } from 'react'
import type { DailySales } from '../../types/dashboard'
import { formatMoney } from '../../utils/formatMoney'
import './SalesChart.css'

const dayLabel = (isoDate: string) => new Date(`${isoDate}T00:00:00`).toLocaleDateString('tr-TR', { day: 'numeric', month: 'short' })

/** Günlük ciro çubukları; yükseklik en yüksek güne göre yüzde olarak CSS değişkeniyle verilir. */
export const SalesChart = ({ sales }: { sales: DailySales[] }) => {
  const max = Math.max(...sales.map((day) => day.revenue), 1)
  return (
    <div className="sales-chart" role="img" aria-label="Günlük satış grafiği">
      {sales.map((day) => (
        <div
          key={day.date}
          className="sales-chart__bar"
          style={{ '--height': `${(day.revenue / max) * 100}%` } as CSSProperties}
          title={`${dayLabel(day.date)}: ${formatMoney(day.revenue)} (${day.orders} sipariş)`}
        >
          <span />
        </div>
      ))}
    </div>
  )
}
