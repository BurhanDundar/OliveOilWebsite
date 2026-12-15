import { useState, type FormEvent } from 'react'
import { getErrorMessage } from '../../../api/ApiError'
import { FormField } from '../../../components/auth/FormField'
import { Button } from '../../../components/ui/Button'
import { orderStatusLabels } from '../../../data/orderStatus'
import { useToast } from '../../../state/useToast'
import { changeOrderStatus } from '../../api/adminOrderApi'
import type { AdminOrder } from '../../types/adminOrder'
import { SelectField } from '../ui/Fields'
import { Panel } from '../ui/Panel'
import './OrderStatusForm.css'

interface OrderStatusFormProps {
  order: AdminOrder
  onChange: (order: AdminOrder) => void
}

export const OrderStatusForm = ({ order, onChange }: OrderStatusFormProps) => {
  const { showToast } = useToast()
  const next = order.allowedNextStatuses
  const [target, setTarget] = useState(next[0] ?? '')
  const [tracking, setTracking] = useState(order.trackingNumber ?? '')
  const [note, setNote] = useState('')
  const [error, setError] = useState('')
  const [isSaving, setIsSaving] = useState(false)

  if (next.length === 0) {
    return (
      <Panel title="Durum">
        <p>Bu sipariş son durumda ({orderStatusLabels[order.status]}); değiştirilemez.</p>
      </Panel>
    )
  }

  const needsTracking = target === 'SHIPPED'
  const isCancel = target === 'CANCELLED'

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault()
    if (needsTracking && !tracking.trim()) {
      setError('Kargoya vermek için takip numarası girin.')
      return
    }
    if (isCancel && !window.confirm('Sipariş iptal edilsin mi? Ürünlerin stoğu geri eklenir.')) return
    setError('')
    setIsSaving(true)
    try {
      onChange(
        await changeOrderStatus(order.id, {
          status: target as AdminOrder['status'],
          ...(needsTracking ? { trackingNumber: tracking.trim() } : {}),
          ...(note.trim() ? { note: note.trim() } : {}),
        }),
      )
      setNote('')
      showToast('Sipariş durumu güncellendi.')
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setIsSaving(false)
    }
  }

  return (
    <Panel title="Durumu güncelle">
      <form className="order-status-form" onSubmit={handleSubmit} noValidate>
        <SelectField id="order-next-status" label="Yeni durum" value={target} onChange={(event) => setTarget(event.target.value as typeof target)}>
          {next.map((status) => (
            <option key={status} value={status}>
              {orderStatusLabels[status]}
            </option>
          ))}
        </SelectField>
        {needsTracking && (
          <FormField id="order-tracking" label="Kargo takip numarası" maxLength={60} value={tracking} onChange={(event) => setTracking(event.target.value)} />
        )}
        <FormField id="order-status-note" label="Not (isteğe bağlı)" maxLength={500} value={note} onChange={(event) => setNote(event.target.value)} />
        {isCancel && <p className="order-status-form__hint">İptalde ürün stokları otomatik olarak geri eklenir.</p>}
        {error && (
          <p role="alert" className="order-status-form__error">
            {error}
          </p>
        )}
        <Button type="submit" disabled={isSaving}>
          {isSaving ? 'Kaydediliyor…' : 'Durumu güncelle'}
        </Button>
      </form>
    </Panel>
  )
}
