import { useEffect, useState } from 'react'
import { Navigate, useLocation, useParams } from 'react-router-dom'
import { ApiError, getErrorMessage } from '../api/ApiError'
import * as orderApi from '../api/orderApi'
import { OrderDetails } from '../components/orders/OrderDetails'
import { ButtonLink } from '../components/ui/Button'
import { Container } from '../components/ui/Container'
import { useAuth } from '../state/useAuth'
import type { Order } from '../types/order'
import './OrderPage.css'

type OrderState = { kind: 'loading' } | { kind: 'ready'; order: Order } | { kind: 'error'; message: string }

export const OrderPage = () => {
  const { orderId = '' } = useParams()
  const { state } = useLocation()
  const { user, status: authStatus } = useAuth()
  const [result, setResult] = useState<OrderState>({ kind: 'loading' })

  useEffect(() => {
    if (!user) return
    orderApi
      .fetchOrder(orderId)
      .then((order) => setResult({ kind: 'ready', order }))
      .catch((error) =>
        setResult({
          kind: 'error',
          message: error instanceof ApiError && error.status === 404 ? 'Sipariş bulunamadı.' : getErrorMessage(error),
        }),
      )
  }, [orderId, user])

  if (authStatus === 'ready' && !user) return <Navigate to="/giris" state={{ from: `/siparisler/${orderId}` }} replace />

  return (
    <Container className="order-page">
      {result.kind === 'loading' && <p role="status">Sipariş yükleniyor…</p>}
      {result.kind === 'error' && <p role="alert">{result.message}</p>}
      {result.kind === 'ready' && (
        <>
          <h1>{state?.justPlaced ? 'Siparişiniz alındı' : 'Sipariş Detayı'}</h1>
          {state?.justPlaced && (
            <p>Teşekkür ederiz! Ödeme altyapısı aktif olduğunda ödeme adımı için sizinle iletişime geçeceğiz.</p>
          )}
          <OrderDetails order={result.order} />
        </>
      )}
      <ButtonLink to="/hesabim" variant="outline">
        Hesabıma Dön
      </ButtonLink>
    </Container>
  )
}
