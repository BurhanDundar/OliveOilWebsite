import { apiRequest } from './httpClient'

export interface PaymentStart {
  paymentId: string
  /** Sağlayıcının barındırdığı ödeme sayfası; müşteri buraya yönlendirilir. */
  redirectUrl: string
}

/** Tutar istemciden alınmaz; sunucu siparişin kendi tutarıyla ödeme oturumu açar. */
export const startPayment = (orderId: string) =>
  apiRequest<PaymentStart>(`/api/v1/orders/${orderId}/payments`, { method: 'POST' })

/** Yalnızca yerel geliştirme (PAYMENT_PROVIDER=fake): test ödeme sayfasındaki seçimi sunucuya bildirir. */
export const completeFakePayment = (token: string, success: boolean) =>
  apiRequest<{ orderId: string; status: string }>(`/api/v1/payments/fake/${encodeURIComponent(token)}/complete`, {
    method: 'POST',
    body: { success },
  })
