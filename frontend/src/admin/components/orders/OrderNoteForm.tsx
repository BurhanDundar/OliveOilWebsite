import { useState, type FormEvent } from 'react'
import { getErrorMessage } from '../../../api/ApiError'
import { Button } from '../../../components/ui/Button'
import { useToast } from '../../../state/useToast'
import { saveOrderNote } from '../../api/adminOrderApi'
import type { AdminOrder } from '../../types/adminOrder'
import { TextAreaField } from '../ui/Fields'
import { Panel } from '../ui/Panel'

interface OrderNoteFormProps {
  order: AdminOrder
  onChange: (order: AdminOrder) => void
}

/** Dahili not: müşteri görmez. */
export const OrderNoteForm = ({ order, onChange }: OrderNoteFormProps) => {
  const { showToast } = useToast()
  const [note, setNote] = useState(order.adminNote ?? '')
  const [isSaving, setIsSaving] = useState(false)

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault()
    setIsSaving(true)
    try {
      onChange(await saveOrderNote(order.id, note))
      showToast('Not kaydedildi.')
    } catch (error) {
      showToast(getErrorMessage(error), 'error')
    } finally {
      setIsSaving(false)
    }
  }

  return (
    <Panel title="Yönetici notu">
      <form onSubmit={handleSubmit} className="order-status-form">
        <TextAreaField
          id="order-admin-note"
          label="Dahili not"
          hint="Yalnızca yöneticiler görür; müşteriye gösterilmez."
          rows={3}
          maxLength={1000}
          value={note}
          onChange={(event) => setNote(event.target.value)}
        />
        <Button type="submit" variant="outline" disabled={isSaving || note === (order.adminNote ?? '')}>
          Notu kaydet
        </Button>
      </form>
    </Panel>
  )
}
