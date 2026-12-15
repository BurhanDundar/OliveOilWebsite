import { useState } from 'react'
import { useLocation } from 'react-router-dom'
import { Container } from '../ui/Container'
import { Icon } from '../ui/Icon'
import { BrandLogo } from './BrandLogo'
import { HeaderActions } from './HeaderActions'
import { MainNavigation } from './MainNavigation'
import './SiteHeader.css'

export const SiteHeader = () => {
  const { pathname } = useLocation()
  // Menü, açıldığı sayfaya bağlıdır; sayfa değişince kendiliğinden kapanır.
  const [menuOpenedOn, setMenuOpenedOn] = useState<string | null>(null)
  const isMenuOpen = menuOpenedOn === pathname

  return (
    <header className="site-header">
      <Container className="site-header__bar">
        <div className="site-header__brand">
          <button
            type="button"
            className="site-header__menu-button"
            aria-label={isMenuOpen ? 'Menüyü kapat' : 'Menüyü aç'}
            aria-expanded={isMenuOpen}
            aria-controls="mobile-navigation"
            onClick={() => setMenuOpenedOn(isMenuOpen ? null : pathname)}
          >
            <Icon name={isMenuOpen ? 'close' : 'menu'} />
          </button>
          <BrandLogo />
        </div>
        <div className="site-header__desktop-nav">
          <MainNavigation />
        </div>
        <HeaderActions />
      </Container>
      {isMenuOpen && (
        <div id="mobile-navigation" className="site-header__mobile-nav">
          <Container>
            <MainNavigation orientation="vertical" onNavigate={() => setMenuOpenedOn(null)} />
          </Container>
        </div>
      )}
    </header>
  )
}
