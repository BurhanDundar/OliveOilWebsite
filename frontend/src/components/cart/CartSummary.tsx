import { formatPrice } from '../../utils/formatPrice'
import { ButtonLink } from '../ui/Button'
import './CartSummary.css'

export const CartSummary = ({ subtotal, canCheckout = true }: { subtotal: number; canCheckout?: boolean }) => (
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
    {!canCheckout && (
      <p className="cart-summary__warning" role="alert">
        Sepetinizde stokta olmayan ürün var. Devam etmek için adedi düşürün ya da ürünü kaldırın.
      </p>
    )}
    <div className="cart-summary__actions">
      <ButtonLink to="/products" variant="outline">
        Alışverişe Devam Et
      </ButtonLink>
      {canCheckout ? (
        <ButtonLink to="/checkout" icon="arrow">
          Ödeme Yap
        </ButtonLink>
      ) : (
        <button type="button" className="button button--primary" disabled>
          Ödeme Yap
        </button>
      )}
    </div>
  </div>
)
