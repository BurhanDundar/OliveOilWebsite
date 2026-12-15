import { ButtonLink } from '../ui/Button'
import './EmptyCart.css'

export const EmptyCart = () => (
  <div className="empty-cart">
    <h2 className="empty-cart__title">Sepetiniz şu an boş</h2>
    <p>Doğal zeytinyağlarımızı keşfederek alışverişe başlayabilirsiniz.</p>
    <ButtonLink to="/products">Ürünlere Göz At</ButtonLink>
  </div>
)
