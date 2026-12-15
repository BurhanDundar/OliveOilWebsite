import { useEffect, useState } from 'react'
import { Navigate, useParams, useSearchParams } from 'react-router-dom'
import { ApiError, getErrorMessage } from '../api/ApiError'
import * as orderApi from '../api/orderApi'
import { startPayment } from '../api/paymentApi'
import { isPaymentOutcome, paymentMessages } from '../data/paymentMessages'
import { goToPaymentPage } from '../utils/paymentRedirect'
import { OrderDetails } from '../components/orders/OrderDetails'
import { Button, ButtonLink } from '../components/ui/Button'
import { Container } from '../components/ui/Container'
import { useAuth } from '../state/useAuth'
import { useToast } from '../state/useToast'
import type { Order } from '../types/order'
import './OrderPage.css'

type OrderState = { kind: 'loading' } | { kind: 'ready'; order: Order } | { kind: 'error'; message: string }

export const OrderPage = () => {
  const { orderId = '' } = useParams()
  const [params] = useSearchParams()
  const { user, status: authStatus } = useAuth()
  const { showToast } = useToast()
  const [result, setResult] = useState<OrderState>({ kind: 'loading' })
  const [isCancelling, setIsCancelling] = useState(false)

  const [isPaying, setIsPaying] = useState(false)
  const outcomeParam = params.get('odeme')
  const outcome = isPaymentOutcome(outcomeParam) ? paymentMessages[outcomeParam] : null

  const pay = async () => {
    setIsPaying(true)
    try {
      goToPaymentPage((await startPayment(orderId)).redirectUrl)
    } catch (error) {
      showToast(getErrorMessage(error), 'error')
      setIsPaying(false)
    }
  }

  const cancel = async () => {
    if (!window.confirm('Siparişinizi iptal etmek istediğinize emin misiniz?')) return
    setIsCancelling(true)
    try {
      setResult({ kind: 'ready', order: await orderApi.cancelOrder(orderId) })
      showToast('Siparişiniz iptal edildi.')
    } catch (error) {
      showToast(getErrorMessage(error), 'error')
    } finally {
      setIsCancelling(false)
    }
  }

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
          <h1>Sipariş Detayı</h1>
          {outcome && (
            <p className={`order-page__notice order-page__notice--${outcome.tone}`} role="status">
              {outcome.text}
            </p>
          )}
          <OrderDetails order={result.order} />
          {result.order.status === 'PENDING_PAYMENT' && (
            <div className="order-page__actions">
              <Button disabled={isPaying || isCancelling} onClick={pay}>
                {isPaying ? 'Yönlendiriliyor…' : 'Hemen Öde'}
              </Button>
              <Button variant="outline" disabled={isCancelling || isPaying} onClick={cancel}>
                Siparişi İptal Et
              </Button>
            </div>
          )}
        </>
      )}
      <ButtonLink to="/hesabim" variant="outline">
        Hesabıma Dön
      </ButtonLink>
    </Container>
  )
}
