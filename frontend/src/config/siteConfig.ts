import type { IconName } from '../components/ui/Icon'

export const siteConfig = {
  brandName: 'TurkseverOliveOil',
  brandSentence: 'Doğanın en değerli mirasını sofranıza taşıyoruz.',
  copyright: `© ${new Date().getFullYear()} TurkseverOliveOil. Tüm hakları saklıdır.`,
  /** Sadece gerçek adresler tanımlandığında footer'da gösterilir. */
  socialLinks: [] as { label: string; href: string }[],
}

export interface NavLink {
  label: string
  to: string
}

export const mainNavigation: NavLink[] = [
  { label: 'Ana Sayfa', to: '/' },
  { label: 'Ürünler', to: '/products' },
  { label: 'Hakkımızda', to: '/about' },
  { label: 'Blog', to: '/blog' },
  { label: 'İletişim', to: '/iletisim' },
]

export const footerQuickLinks: NavLink[] = [
  { label: 'Ana Sayfa', to: '/' },
  { label: 'Ürünler', to: '/products' },
  { label: 'Hakkımızda', to: '/about' },
  { label: 'İletişim', to: '/iletisim' },
]

export const footerHelpLinks: NavLink[] = [
  { label: 'Sık Sorulan Sorular', to: '/sss' },
  { label: 'Teslimat', to: '/teslimat' },
  { label: 'İade ve Değişim', to: '/iade-degisim' },
  { label: 'Gizlilik Politikası', to: '/gizlilik' },
]

export interface TrustItem {
  icon: IconName
  title: string
  detail?: string
}

export const trustItems: TrustItem[] = [
  { icon: 'leaf', title: '%100 Doğal', detail: 'Katkısız' },
  { icon: 'truck', title: 'Hızlı Teslimat', detail: '(1–3 İş Günü)' },
  { icon: 'shield', title: 'Güvenli Ödeme' },
]

/** İçeriği henüz hazır olmayan sayfalar için ortak "yakında" sayfaları. */
export const placeholderPages = [
  { path: '/blog', title: 'Blog', description: 'Yazılarımız çok yakında burada olacak.' },
  { path: '/iletisim', title: 'İletişim', description: 'İletişim bilgilerimiz çok yakında burada olacak.' },
  { path: '/hesabim', title: 'Hesabım', description: 'Üyelik ve giriş özelliği henüz aktif değil.' },
  { path: '/sss', title: 'Sık Sorulan Sorular', description: 'Bu içerik hazırlanıyor.' },
  { path: '/teslimat', title: 'Teslimat', description: 'Teslimat bilgileri hazırlanıyor.' },
  { path: '/iade-degisim', title: 'İade ve Değişim', description: 'İade ve değişim koşulları hazırlanıyor.' },
  { path: '/gizlilik', title: 'Gizlilik Politikası', description: 'Gizlilik politikası hazırlanıyor.' },
  { path: '/checkout', title: 'Ödeme', description: 'Ödeme altyapısı henüz entegre edilmedi. Sepetiniz kaydedildi.' },
]
