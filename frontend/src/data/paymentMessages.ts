export type PaymentOutcome = 'basarili' | 'basarisiz' | 'inceleme' | 'bekliyor' | 'hata'

/** Ödeme sonrası sipariş sayfasının üstünde gösterilen mesajlar (adres çubuğundaki ?odeme= değerine göre). */
export const paymentMessages: Record<PaymentOutcome, { text: string; tone: 'success' | 'error' | 'info' }> = {
  basarili: { text: 'Ödemeniz alındı. Siparişiniz hazırlanmak üzere işleme alındı. Teşekkür ederiz!', tone: 'success' },
  basarisiz: { text: 'Ödeme tamamlanamadı. Kartınızdan para çekilmedi; tekrar deneyebilirsiniz.', tone: 'error' },
  inceleme: {
    text: 'Ödemeniz alındı ancak siparişinizde bir sorun oluştu. Ekibimiz sizinle iletişime geçecek; yeniden ödeme yapmayın.',
    tone: 'info',
  },
  bekliyor: { text: 'Ödeme sonucu henüz alınamadı. Birkaç dakika içinde bu sayfayı yenileyin.', tone: 'info' },
  hata: { text: 'Ödeme sonucu doğrulanamadı. Siparişlerinizi kontrol edin; sorun sürerse bizimle iletişime geçin.', tone: 'error' },
}

export const isPaymentOutcome = (value: string | null): value is PaymentOutcome =>
  value !== null && Object.hasOwn(paymentMessages, value)
