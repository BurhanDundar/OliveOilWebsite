import { MAX_QUANTITY, MIN_QUANTITY } from '../../state/cartTypes'
import { Icon } from '../ui/Icon'
import './QuantitySelector.css'

interface QuantitySelectorProps {
  value: number
  onChange: (quantity: number) => void
  label: string
  /** Stok gibi bir üst sınır varsa MAX_QUANTITY'den küçük olabilir. */
  max?: number
}

export const QuantitySelector = ({ value, onChange, label, max = MAX_QUANTITY }: QuantitySelectorProps) => (
  <div className="quantity-selector" role="group" aria-label={label}>
    <button
      type="button"
      aria-label="Adedi azalt"
      disabled={value <= MIN_QUANTITY}
      onClick={() => onChange(value - 1)}
    >
      <Icon name="minus" size={16} />
    </button>
    <span className="quantity-selector__value" aria-live="polite">
      {value}
    </span>
    <button
      type="button"
      aria-label="Adedi artır"
      disabled={value >= Math.min(max, MAX_QUANTITY)}
      onClick={() => onChange(value + 1)}
    >
      <Icon name="plus" size={16} />
    </button>
  </div>
)
