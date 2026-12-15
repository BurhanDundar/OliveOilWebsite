import { searchOrders } from '../api/adminOrderApi'
import { OrderFilters } from '../components/orders/OrderFilters'
import { OrderTable } from '../components/orders/OrderTable'
import { PageHeader } from '../components/ui/PageHeader'
import { Pagination } from '../components/ui/Pagination'
import { useAdminResource } from '../hooks/useAdminResource'
import { useUrlFilters } from '../hooks/useUrlFilters'

const defaults = { q: '', status: '', from: '', to: '', sort: 'created-desc' }

export const OrdersAdminPage = () => {
  const { filters, update, queryKey } = useUrlFilters(defaults)
  const { status, data, error, reload } = useAdminResource(() => searchOrders(filters), queryKey)

  return (
    <>
      <PageHeader title="Siparişler" description="Gelen siparişleri arayın, durumlarını ve kargo bilgilerini yönetin." />
      <OrderFilters values={filters} onChange={update} />
      {status === 'error' && (
        <p role="alert">
          {error} <button onClick={reload}>Tekrar dene</button>
        </p>
      )}
      {status === 'loading' && !data && <p role="status">Yükleniyor…</p>}
      {data && data.items.length === 0 && <p className="admin-empty">Filtrelere uyan sipariş bulunamadı.</p>}
      {data && data.items.length > 0 && (
        <>
          <OrderTable orders={data.items} />
          <Pagination page={data.page} totalPages={data.totalPages} totalItems={data.totalItems} onChange={(page) => update({ page })} />
        </>
      )}
    </>
  )
}
