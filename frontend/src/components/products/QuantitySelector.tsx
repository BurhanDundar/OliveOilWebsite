import { MAX_QUANTITY, MIN_QUANTITY } from '../../state/cartTypes'
import { Icon } from '../ui/Icon'
import './QuantitySelector.css'

interface QuantitySelectorProps {
  value: number
  onChange: (quantity: number) => void
  label: string
}

export const QuantitySelector = ({ value, onChange, label }: QuantitySelectorProps) => (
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
      disabled={value >= MAX_QUANTITY}
      onClick={() => onChange(value + 1)}
    >
      <Icon name="plus" size={16} />
    </button>
  </div>
)
