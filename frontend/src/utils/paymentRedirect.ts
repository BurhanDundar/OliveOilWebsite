/** Sağlayıcının ödeme sayfasına tam sayfa yönlendirme (SPA içi geçiş değildir). */
export const goToPaymentPage = (redirectUrl: string) => window.location.assign(redirectUrl)
