import { Navigate, useNavigate } from 'react-router-dom'
import * as orderApi from '../api/orderApi'
import { startPayment } from '../api/paymentApi'
import { AddressForm } from '../components/checkout/AddressForm'
import { OrderSummary } from '../components/checkout/OrderSummary'
import { EmptyCart } from '../components/cart/EmptyCart'
import { ButtonLink } from '../components/ui/Button'
import { Container } from '../components/ui/Container'
import { PageHero } from '../components/ui/PageHero'
import { goToPaymentPage } from '../utils/paymentRedirect'
import { useAuth } from '../state/useAuth'
import { useCart } from '../state/useCart'
import type { ShippingAddress } from '../types/order'
import './CheckoutPage.css'

export const CheckoutPage = () => {
  const { user, status: authStatus } = useAuth()
  const { lines, subtotal, status: cartStatus, reload } = useCart()
  const navigate = useNavigate()

  const placeOrder = async (address: ShippingAddress) => {
    const order = await orderApi.placeOrder(address)
    await reload() // sunucu sepeti artık boş
    try {
      goToPaymentPage((await startPayment(order.id)).redirectUrl)
    } catch {
      // Ödeme başlatılamadı: sipariş kayıtlıdır, müşteri sipariş sayfasından tekrar deneyebilir.
      navigate(`/siparisler/${order.id}?odeme=hata`, { replace: true })
    }
  }

  const renderContent = () => {
    if (authStatus === 'loading' || cartStatus === 'loading') {
      return (
        <p className="checkout-page__status" role="status">
          Yükleniyor…
        </p>
      )
    }
    if (!user) return <Navigate to="/giris" state={{ from: '/checkout' }} replace />
    if (lines.length === 0) return <EmptyCart />
    if (lines.some((line) => !line.available)) {
      return (
        <div className="checkout-page__status" role="alert">
          <p>Sepetinizdeki bazı ürünler şu an yeterli stokta değil.</p>
          <ButtonLink to="/cart">Sepeti Düzenle</ButtonLink>
        </div>
      )
    }

    return (
      <div className="checkout-page__content">
        <AddressForm initialFullName={user.fullName} onSubmit={placeOrder} />
        <OrderSummary lines={lines} total={subtotal} />
      </div>
    )
  }

  return (
    <>
      <PageHero
        title="Ödeme"
        description="Teslimat bilgilerinizi girerek siparişinizi oluşturun."
        image="/images/oil-pour.svg"
        imageAlt="Zeytinyağı dökülürken (yer tutucu görsel)"
      />
      <Container className="checkout-page">{renderContent()}</Container>
    </>
  )
}
