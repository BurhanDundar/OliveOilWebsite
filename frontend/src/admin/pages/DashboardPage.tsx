import { useState } from 'react'
import { fetchDashboard } from '../api/dashboardApi'
import { KpiCards } from '../components/dashboard/KpiCards'
import { LowStockList } from '../components/dashboard/LowStockList'
import { OrderStatusSummary } from '../components/dashboard/OrderStatusSummary'
import { SalesChart } from '../components/dashboard/SalesChart'
import { TopProducts } from '../components/dashboard/TopProducts'
import { SelectField } from '../components/ui/Fields'
import { PageHeader } from '../components/ui/PageHeader'
import { Panel } from '../components/ui/Panel'
import { useAdminResource } from '../hooks/useAdminResource'
import './DashboardPage.css'

const periods = [7, 30, 90]

export const DashboardPage = () => {
  const [days, setDays] = useState(30)
  const { status, data, error, reload } = useAdminResource(() => fetchDashboard(days), String(days))

  return (
    <>
      <PageHeader
        title="Genel Bakış"
        description="Satış, sipariş ve stok durumunuza tek bakışta ulaşın."
        actions={
          <SelectField id="dashboard-days" label="Dönem" value={days} onChange={(event) => setDays(Number(event.target.value))}>
            {periods.map((value) => (
              <option key={value} value={value}>
                Son {value} gün
              </option>
            ))}
          </SelectField>
        }
      />
      {status === 'error' && (
        <p role="alert">
          {error} <button onClick={reload}>Tekrar dene</button>
        </p>
      )}
      {status === 'loading' && !data && <p role="status">Yükleniyor…</p>}
      {data && (
        <div className="dashboard-page">
          <KpiCards data={data} />
          <Panel title="Günlük ciro" className="dashboard-page__wide">
            <SalesChart sales={data.dailySales} />
          </Panel>
          <Panel title="Sipariş durumları">
            <OrderStatusSummary counts={data.ordersByStatus} />
          </Panel>
          <Panel title="Düşük stok">
            <div className="admin-table-wrap">
              <LowStockList products={data.lowStock} />
            </div>
          </Panel>
          <Panel title="En çok satanlar">
            <div className="admin-table-wrap">
              <TopProducts products={data.topProducts} />
            </div>
          </Panel>
          <Panel title="Katalog">
            <ul className="dashboard-page__catalog">
              <li>Yayında ürün: <strong>{data.catalog.activeProducts}</strong></li>
              <li>Taslak ürün: <strong>{data.catalog.draftProducts}</strong></li>
              <li>Tükenen ürün: <strong>{data.catalog.outOfStockProducts}</strong></li>
              <li>Müşteri: <strong>{data.catalog.customers}</strong></li>
            </ul>
          </Panel>
        </div>
      )}
    </>
  )
}
