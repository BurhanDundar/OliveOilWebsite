import { Link } from 'react-router-dom'
import { useCart } from '../../state/useCart'
import type { CartLine } from '../../state/cartTypes'
import { formatPrice } from '../../utils/formatPrice'
import { PriceTag } from '../products/PriceTag'
import { QuantitySelector } from '../products/QuantitySelector'
import { Icon } from '../ui/Icon'
import './CartItem.css'

export const CartItem = ({ line }: { line: CartLine }) => {
  const { setQuantity, removeItem } = useCart()
  const { product, quantity, lineTotal, available, availableQuantity } = line
  const fullName = `${product.name} ${product.volume}`

  return (
    <li className="cart-item">
      <Link to={`/products/${product.slug}`} className="cart-item__product">
        <img src={product.image} alt="" width={72} height={90} />
        <span>
          <span className="cart-item__name">{product.name}</span>
          <span className="cart-item__volume">{product.volume}</span>
          {!available && (
            <span className="cart-item__warning" role="alert">
              {availableQuantity ? `Stokta yalnızca ${availableQuantity} adet var.` : 'Bu ürün şu an satışta değil.'}
            </span>
          )}
        </span>
      </Link>
      <p className="cart-item__cell cart-item__price" data-label="Fiyat">
        <PriceTag product={product} />
      </p>
      <div className="cart-item__cell" data-label="Adet">
        <QuantitySelector
          value={quantity}
          label={`${fullName} adedi`}
          max={availableQuantity}
          onChange={(next) => setQuantity(product.id, next)}
        />
      </div>
      <p className="cart-item__cell cart-item__total" data-label="Toplam">
        {formatPrice(lineTotal)}
      </p>
      <button
        type="button"
        className="cart-item__remove"
        aria-label={`${fullName} ürününü sepetten kaldır`}
        onClick={() => removeItem(product.id)}
      >
        <Icon name="trash" size={18} />
      </button>
    </li>
  )
}
