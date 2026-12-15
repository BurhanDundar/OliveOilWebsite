import type { ReactNode } from 'react'
import { useProducts } from '../../state/useProducts'
import { Button } from './Button'
import './CatalogGate.css'

/** Ürünler yüklenene kadar durum mesajı gösterir; hazır olunca içeriği çizer. */
export const CatalogGate = ({ children }: { children: ReactNode }) => {
  const { status, reload } = useProducts()

  if (status === 'loading') {
    return (
      <p className="catalog-gate" role="status">
        Ürünler yükleniyor…
      </p>
    )
  }

  if (status === 'error') {
    return (
      <div className="catalog-gate" role="alert">
        <p>Ürünler şu anda yüklenemedi.</p>
        <Button variant="outline" onClick={reload}>
          Tekrar Dene
        </Button>
      </div>
    )
  }

  return <>{children}</>
}
