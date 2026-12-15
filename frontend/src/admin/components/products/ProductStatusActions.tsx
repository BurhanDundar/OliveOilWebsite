import { useState } from 'react'
import { getErrorMessage } from '../../../api/ApiError'
import { Button } from '../../../components/ui/Button'
import { useToast } from '../../../state/useToast'
import { changeProductStatus } from '../../api/adminProductApi'
import type { AdminProduct, ProductStatus } from '../../types/adminProduct'
import { Badge } from '../ui/Badge'
import { Panel } from '../ui/Panel'
import { productStatusLabels } from '../ui/statusLabels'
import './ProductStatusActions.css'

interface Action {
  to: ProductStatus
  label: string
  variant: 'primary' | 'outline'
  confirm?: string
}

const actionsFor = (status: ProductStatus): Action[] => {
  switch (status) {
    case 'ACTIVE':
      return [
        { to: 'DRAFT', label: 'Yayından kaldır (taslak)', variant: 'outline' },
        { to: 'ARCHIVED', label: 'Arşivle', variant: 'outline', confirm: 'Ürün mağazadan kaldırılır. Arşivlensin mi?' },
      ]
    case 'DRAFT':
      return [
        { to: 'ACTIVE', label: 'Yayınla', variant: 'primary' },
        { to: 'ARCHIVED', label: 'Arşivle', variant: 'outline', confirm: 'Ürün arşivlensin mi?' },
      ]
    case 'ARCHIVED':
      return [{ to: 'DRAFT', label: 'Taslağa al', variant: 'outline' }]
  }
}

interface ProductStatusActionsProps {
  product: AdminProduct
  onChange: (product: AdminProduct) => void
}

export const ProductStatusActions = ({ product, onChange }: ProductStatusActionsProps) => {
  const { showToast } = useToast()
  const [isBusy, setIsBusy] = useState(false)
  const current = productStatusLabels[product.status]

  const run = async (action: Action) => {
    if (action.confirm && !window.confirm(action.confirm)) return
    setIsBusy(true)
    try {
      onChange(await changeProductStatus(product.id, action.to))
      showToast('Ürün durumu güncellendi.')
    } catch (error) {
      showToast(getErrorMessage(error), 'error')
    } finally {
      setIsBusy(false)
    }
  }

  return (
    <Panel title="Yayın durumu">
      <p>
        Şu an: <Badge tone={current.tone}>{current.label}</Badge>
      </p>
      {product.status !== 'ACTIVE' && product.images.length === 0 && (
        <p className="product-status__hint">Yayınlamak için en az bir görsel yükleyin.</p>
      )}
      <div className="product-status__actions">
        {actionsFor(product.status).map((action) => (
          <Button key={action.to} variant={action.variant} disabled={isBusy} onClick={() => run(action)}>
            {action.label}
          </Button>
        ))}
      </div>
    </Panel>
  )
}
