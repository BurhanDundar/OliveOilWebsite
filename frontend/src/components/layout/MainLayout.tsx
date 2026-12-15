import { Outlet } from 'react-router-dom'
import { ScrollToTop } from './ScrollToTop'
import { SiteFooter } from './SiteFooter'
import { SiteHeader } from './SiteHeader'
import './MainLayout.css'

export const MainLayout = () => (
  <div className="main-layout">
    <ScrollToTop />
    <SiteHeader />
    <main className="main-layout__content">
      <Outlet />
    </main>
    <SiteFooter />
  </div>
)
