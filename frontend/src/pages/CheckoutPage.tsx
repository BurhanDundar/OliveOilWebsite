import { Navigate, useNavigate } from 'react-router-dom'
import * as orderApi from '../api/orderApi'
import { AddressForm } from '../components/checkout/AddressForm'
import { OrderSummary } from '../components/checkout/OrderSummary'
import { EmptyCart } from '../components/cart/EmptyCart'
import { Container } from '../components/ui/Container'
import { PageHero } from '../components/ui/PageHero'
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
    navigate(`/siparisler/${order.id}`, { state: { justPlaced: true } })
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
