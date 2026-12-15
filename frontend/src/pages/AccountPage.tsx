import { useEffect, useState } from 'react'
import { Navigate } from 'react-router-dom'
import * as orderApi from '../api/orderApi'
import { OrderList } from '../components/orders/OrderList'
import { Button, ButtonLink } from '../components/ui/Button'
import { Container } from '../components/ui/Container'
import { useAuth } from '../state/useAuth'
import type { Order } from '../types/order'
import './AccountPage.css'

export const AccountPage = () => {
  const { user, status, logout } = useAuth()
  const [orders, setOrders] = useState<Order[] | null>(null)
  const [ordersFailed, setOrdersFailed] = useState(false)

  useEffect(() => {
    if (!user) return
    orderApi
      .fetchOrders()
      .then(setOrders)
      .catch(() => setOrdersFailed(true))
  }, [user])

  if (status === 'loading') {
    return (
      <Container className="account-page">
        <p role="status">Hesabınız yükleniyor…</p>
      </Container>
    )
  }
  if (!user) return <Navigate to="/giris" replace />

  return (
    <Container className="account-page">
      <h1>Hesabım</h1>
      <dl className="account-page__details">
        <div>
          <dt>Ad Soyad</dt>
          <dd>{user.fullName}</dd>
        </div>
        <div>
          <dt>E-posta</dt>
          <dd>{user.email}</dd>
        </div>
      </dl>
      <section className="account-page__orders" aria-label="Siparişlerim">
        <h2>Siparişlerim</h2>
        {ordersFailed && <p role="alert">Siparişler yüklenemedi.</p>}
        {!ordersFailed && orders === null && <p role="status">Yükleniyor…</p>}
        {orders?.length === 0 && <p>Henüz siparişiniz yok.</p>}
        {orders && orders.length > 0 && <OrderList orders={orders} />}
      </section>
      {user.role === 'ADMIN' && (
        <ButtonLink to="/admin" icon="arrow">
          Yönetim Paneli
        </ButtonLink>
      )}
      <Button variant="outline" onClick={logout}>
        Çıkış Yap
      </Button>
    </Container>
  )
}
