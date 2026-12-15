import { FormField } from '../../../components/auth/FormField'
import { orderStatusLabels } from '../../../data/orderStatus'
import type { OrderStatus } from '../../../types/order'
import { DebouncedSearch } from '../ui/DebouncedSearch'
import { SelectField } from '../ui/Fields'
import './OrderFilters.css'

export interface OrderFilterValues {
  q: string
  status: string
  from: string
  to: string
  sort: string
}

interface OrderFiltersProps {
  values: OrderFilterValues
  onChange: (patch: Partial<OrderFilterValues>) => void
}

export const OrderFilters = ({ values, onChange }: OrderFiltersProps) => (
  <form className="order-filters" role="search" onSubmit={(event) => event.preventDefault()}>
    <DebouncedSearch
      id="order-search"
      label="Ara"
      placeholder="Sipariş no, müşteri, telefon, takip no…"
      value={values.q}
      onCommit={(q) => onChange({ q })}
    />
    <SelectField id="order-status" label="Durum" value={values.status} onChange={(event) => onChange({ status: event.target.value })}>
      <option value="">Tümü</option>
      {(Object.keys(orderStatusLabels) as OrderStatus[]).map((status) => (
        <option key={status} value={status}>
          {orderStatusLabels[status]}
        </option>
      ))}
    </SelectField>
    <FormField id="order-from" label="Başlangıç" type="date" value={values.from} max={values.to || undefined} onChange={(event) => onChange({ from: event.target.value })} />
    <FormField id="order-to" label="Bitiş" type="date" value={values.to} min={values.from || undefined} onChange={(event) => onChange({ to: event.target.value })} />
    <SelectField id="order-sort" label="Sırala" value={values.sort} onChange={(event) => onChange({ sort: event.target.value })}>
      <option value="created-desc">Yeniden eskiye</option>
      <option value="created-asc">Eskiden yeniye</option>
      <option value="total-desc">Tutar (azalan)</option>
      <option value="total-asc">Tutar (artan)</option>
    </SelectField>
  </form>
)
