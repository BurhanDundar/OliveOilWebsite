import type { CartLine } from '../../state/cartTypes'
import { formatPrice } from '../../utils/formatPrice'
import './OrderSummary.css'

export const OrderSummary = ({ lines, total }: { lines: CartLine[]; total: number }) => (
  <aside className="order-summary" aria-label="Sipariş özeti">
    <h2>Sipariş Özeti</h2>
    <ul>
      {lines.map(({ product, quantity, lineTotal }) => (
        <li key={product.id}>
          <span>
            {product.name} {product.volume} × {quantity}
          </span>
          <span>{formatPrice(lineTotal)}</span>
        </li>
      ))}
    </ul>
    <p className="order-summary__total">
      <span>Toplam</span>
      <span>{formatPrice(total)}</span>
    </p>
    <p className="order-summary__note">Ödeme altyapısı henüz aktif değil; siparişiniz “ödeme bekleniyor” olarak kaydedilir.</p>
  </aside>
)
