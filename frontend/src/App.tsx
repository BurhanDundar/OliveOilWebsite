import { lazy, Suspense } from 'react'
import { Route, Routes } from 'react-router-dom'
import { MainLayout } from './components/layout/MainLayout'
import { placeholderPages } from './config/siteConfig'
import { AboutPage } from './pages/AboutPage'
import { AccountPage } from './pages/AccountPage'
import { AuthPage } from './pages/AuthPage'
import { CartPage } from './pages/CartPage'
import { CheckoutPage } from './pages/CheckoutPage'
import { FakePaymentPage } from './pages/FakePaymentPage'
import { HomePage } from './pages/HomePage'
import { NotFoundPage } from './pages/NotFoundPage'
import { OrderPage } from './pages/OrderPage'
import { PlaceholderPage } from './pages/PlaceholderPage'
import { ProductDetailPage } from './pages/ProductDetailPage'
import { ProductsPage } from './pages/ProductsPage'

const AdminApp = lazy(() => import('./admin/AdminApp').then((module) => ({ default: module.AdminApp })))

export const App = () => (
  <Routes>
    <Route
      path="admin/*"
      element={
        <Suspense fallback={<p role="status">Yükleniyor…</p>}>
          <AdminApp />
        </Suspense>
      }
    />
    <Route element={<MainLayout />}>
      <Route index element={<HomePage />} />
      <Route path="products" element={<ProductsPage />} />
      <Route path="products/:slug" element={<ProductDetailPage />} />
      <Route path="cart" element={<CartPage />} />
      <Route path="about" element={<AboutPage />} />
      <Route path="checkout" element={<CheckoutPage />} />
      <Route path="siparisler/:orderId" element={<OrderPage />} />
      <Route path="odeme/test" element={<FakePaymentPage />} />
      <Route path="giris" element={<AuthPage mode="login" />} />
      <Route path="kayit" element={<AuthPage mode="register" />} />
      <Route path="hesabim" element={<AccountPage />} />
      {placeholderPages.map(({ path, title, description }) => (
        <Route key={path} path={path} element={<PlaceholderPage title={title} description={description} />} />
      ))}
      <Route path="*" element={<NotFoundPage />} />
    </Route>
  </Routes>
)
