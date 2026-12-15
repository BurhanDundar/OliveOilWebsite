import { useState, type FormEvent } from 'react'
import { getErrorMessage } from '../../../api/ApiError'
import { FormField } from '../../../components/auth/FormField'
import { Button } from '../../../components/ui/Button'
import { useToast } from '../../../state/useToast'
import { adjustStock, fetchStockMovements } from '../../api/adminProductApi'
import { useAdminResource } from '../../hooks/useAdminResource'
import type { AdminProduct, StockMovement } from '../../types/adminProduct'
import { formatDate } from '../../../utils/formatDate'
import { Badge } from '../ui/Badge'
import { Panel } from '../ui/Panel'
import { stockStateLabels } from '../ui/statusLabels'
import './ProductStock.css'

const reasonLabels: Record<StockMovement['reason'], string> = {
  INITIAL: 'Başlangıç stoğu',
  ORDER_PLACED: 'Sipariş',
  ORDER_CANCELLED: 'Sipariş iptali (iade)',
  ADMIN_ADJUSTMENT: 'Yönetici düzeltmesi',
}

interface ProductStockProps {
  product: AdminProduct
  onChange: (product: AdminProduct) => void
}

export const ProductStock = ({ product, onChange }: ProductStockProps) => {
  const { showToast } = useToast()
  const [delta, setDelta] = useState('')
  const [note, setNote] = useState('')
  const [error, setError] = useState('')
  const [isSaving, setIsSaving] = useState(false)
  // Stok değişince geçmiş yeniden yüklensin diye anahtar olarak güncel stok + güncelleme zamanı kullanılır.
  const movements = useAdminResource(() => fetchStockMovements(product.id), `${product.id}:${product.updatedAt}`)
  const state = stockStateLabels[product.stockState]

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault()
    const amount = Number(delta)
    if (!Number.isInteger(amount) || amount === 0) {
      setError('Sıfırdan farklı bir tam sayı girin (ör. 20 veya -3).')
      return
    }
    setError('')
    setIsSaving(true)
    try {
      onChange(await adjustStock(product.id, amount, note.trim()))
      setDelta('')
      setNote('')
      showToast('Stok güncellendi.')
    } catch (err) {
      setError(getErrorMessage(err))
    } finally {
      setIsSaving(false)
    }
  }

  return (
    <Panel title="Stok">
      <p className="product-stock__current">
        <strong>{product.stockQuantity}</strong> adet <Badge tone={state.tone}>{state.label}</Badge>
      </p>
      <form className="product-stock__form" onSubmit={handleSubmit} noValidate>
        <FormField
          id="stock-delta"
          label="Değişim"
          hint="Artırmak için pozitif, azaltmak için negatif sayı."
          inputMode="numeric"
          value={delta}
          error={error}
          onChange={(event) => setDelta(event.target.value)}
        />
        <FormField id="stock-note" label="Not (isteğe bağlı)" maxLength={255} value={note} onChange={(event) => setNote(event.target.value)} />
        <Button type="submit" disabled={isSaving}>
          Stoğu güncelle
        </Button>
      </form>

      <h3>Stok geçmişi</h3>
      {movements.status === 'loading' && !movements.data && <p role="status">Yükleniyor…</p>}
      {movements.data && movements.data.items.length === 0 && <p className="admin-empty">Kayıt yok.</p>}
      {movements.data && movements.data.items.length > 0 && (
        <div className="admin-table-wrap">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Tarih</th>
                <th>Neden</th>
                <th className="admin-table__number">Değişim</th>
                <th className="admin-table__number">Kalan</th>
              </tr>
            </thead>
            <tbody>
              {movements.data.items.map((movement) => (
                <tr key={movement.id}>
                  <td>{formatDate(movement.createdAt)}</td>
                  <td>
                    {reasonLabels[movement.reason]}
                    {movement.note && <small className="product-stock__note"> — {movement.note}</small>}
                  </td>
                  <td className="admin-table__number">{movement.delta > 0 ? `+${movement.delta}` : movement.delta}</td>
                  <td className="admin-table__number">{movement.stockAfter}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </Panel>
  )
}
