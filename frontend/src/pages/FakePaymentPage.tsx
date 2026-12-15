import { useState } from 'react'
import { Navigate, useNavigate, useSearchParams } from 'react-router-dom'
import { getErrorMessage } from '../api/ApiError'
import { completeFakePayment } from '../api/paymentApi'
import { Button } from '../components/ui/Button'
import { Container } from '../components/ui/Container'
import { useAuth } from '../state/useAuth'
import './FakePaymentPage.css'

/**
 * Gerçek ödeme sağlayıcısı yokken ödeme akışını denemek için sahte ödeme sayfası. Para çekilmez.
 * Backend'de PAYMENT_PROVIDER=fake değilse ilgili uç yoktur ve bu sayfa hata gösterir.
 */
export const FakePaymentPage = () => {
  const [params] = useSearchParams()
  const token = params.get('token') ?? ''
  const { user, status } = useAuth()
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const [isBusy, setIsBusy] = useState(false)

  if (status === 'ready' && !user) return <Navigate to="/giris" replace />

  const choose = async (success: boolean) => {
    setIsBusy(true)
    setError('')
    try {
      const result = await completeFakePayment(token, success)
      const outcome = { SUCCEEDED: 'basarili', FAILED: 'basarisiz', REVIEW_REQUIRED: 'inceleme' }[result.status] ?? 'bekliyor'
      navigate(`/siparisler/${result.orderId}?odeme=${outcome}`, { replace: true })
    } catch (err) {
      setError(getErrorMessage(err))
      setIsBusy(false)
    }
  }

  return (
    <Container className="fake-payment">
      <h1>Test Ödeme Sayfası</h1>
      <p>Bu bir deneme ekranıdır; gerçek ödeme alınmaz. Canlıda burada ödeme sağlayıcısının güvenli sayfası açılır.</p>
      <div className="fake-payment__actions">
        <Button disabled={isBusy || !token} onClick={() => choose(true)}>
          Ödemeyi başarılı say
        </Button>
        <Button variant="outline" disabled={isBusy || !token} onClick={() => choose(false)}>
          Ödemeyi başarısız say
        </Button>
      </div>
      {error && <p role="alert">{error}</p>}
    </Container>
  )
}
