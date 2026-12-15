import { CartList } from '../components/cart/CartList'
import { CartSummary } from '../components/cart/CartSummary'
import { EmptyCart } from '../components/cart/EmptyCart'
import { Container } from '../components/ui/Container'
import { PageHero } from '../components/ui/PageHero'
import { useCart } from '../state/useCart'
import './CartPage.css'

export const CartPage = () => {
  const { lines, subtotal, status } = useCart()

  return (
    <>
      <PageHero
        title="Sepetim"
        description="Sepetinizdeki ürünleri inceleyin."
        image="/images/oil-pour.svg"
        imageAlt="Zeytinyağı dökülürken (yer tutucu görsel)"
      />
      <Container>
        {status === 'loading' ? (
          <p className="cart-page__loading" role="status">
            Sepetiniz yükleniyor…
          </p>
        ) : lines.length === 0 ? (
          <EmptyCart />
        ) : (
          <section aria-label="Sepet içeriği" className="cart-page__content">
            <CartList lines={lines} />
            <CartSummary subtotal={subtotal} canCheckout={lines.every((line) => line.available)} />
          </section>
        )}
      </Container>
    </>
  )
}
