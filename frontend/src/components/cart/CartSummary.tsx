import { formatPrice } from '../../utils/formatPrice'
import { ButtonLink } from '../ui/Button'
import './CartSummary.css'

export const CartSummary = ({ subtotal }: { subtotal: number }) => (
  <div className="cart-summary">
    <dl className="cart-summary__totals">
      <div>
        <dt>Ara Toplam</dt>
        <dd>{formatPrice(subtotal)}</dd>
      </div>
      <div className="cart-summary__total">
        <dt>Toplam</dt>
        <dd>{formatPrice(subtotal)}</dd>
      </div>
    </dl>
    <div className="cart-summary__actions">
      <ButtonLink to="/products" variant="outline">
        Alışverişe Devam Et
      </ButtonLink>
      <ButtonLink to="/checkout" icon="arrow">
        Ödeme Yap
      </ButtonLink>
    </div>
  </div>
)
