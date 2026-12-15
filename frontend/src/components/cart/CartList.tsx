import type { CartLine } from '../../state/cartTypes'
import { CartItem } from './CartItem'
import './CartList.css'

export const CartList = ({ lines }: { lines: CartLine[] }) => (
  <div className="cart-list">
    <div className="cart-list__header" aria-hidden="true">
      <span>Ürün</span>
      <span>Fiyat</span>
      <span>Adet</span>
      <span>Toplam</span>
      <span />
    </div>
    <ul>
      {lines.map((line) => (
        <CartItem key={line.product.id} line={line} />
      ))}
    </ul>
  </div>
)
