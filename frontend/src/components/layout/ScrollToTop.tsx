import { useEffect } from 'react'
import { useLocation } from 'react-router-dom'

/** Sayfa değiştiğinde en üste kaydırır. */
export const ScrollToTop = () => {
  const { pathname } = useLocation()

  useEffect(() => {
    window.scrollTo(0, 0)
  }, [pathname])

  return null
}
