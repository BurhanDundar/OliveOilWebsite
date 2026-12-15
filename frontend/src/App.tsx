import { Route, Routes } from 'react-router-dom'
import { MainLayout } from './components/layout/MainLayout'
import { placeholderPages } from './config/siteConfig'
import { AboutPage } from './pages/AboutPage'
import { AccountPage } from './pages/AccountPage'
import { AuthPage } from './pages/AuthPage'
import { CartPage } from './pages/CartPage'
import { CheckoutPage } from './pages/CheckoutPage'
import { HomePage } from './pages/HomePage'
import { NotFoundPage } from './pages/NotFoundPage'
import { OrderPage } from './pages/OrderPage'
import { PlaceholderPage } from './pages/PlaceholderPage'
import { ProductDetailPage } from './pages/ProductDetailPage'
import { ProductsPage } from './pages/ProductsPage'

export const App = () => (
  <Routes>
    <Route element={<MainLayout />}>
      <Route index element={<HomePage />} />
      <Route path="products" element={<ProductsPage />} />
      <Route path="products/:slug" element={<ProductDetailPage />} />
      <Route path="cart" element={<CartPage />} />
      <Route path="about" element={<AboutPage />} />
      <Route path="checkout" element={<CheckoutPage />} />
      <Route path="siparisler/:orderId" element={<OrderPage />} />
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
