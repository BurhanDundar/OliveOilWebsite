import { Route, Routes } from 'react-router-dom'
import { NotFoundPage } from '../pages/NotFoundPage'
import { AdminLayout } from './components/layout/AdminLayout'
import { DashboardPage } from './pages/DashboardPage'
import { AuditLogPage } from './pages/AuditLogPage'
import { OrderDetailPage } from './pages/OrderDetailPage'
import { OrdersAdminPage } from './pages/OrdersAdminPage'
import { ProductEditPage } from './pages/ProductEditPage'
import { ProductsAdminPage } from './pages/ProductsAdminPage'
import { UsersAdminPage } from './pages/UsersAdminPage'
import './components/ui/table.css'

/** Yönetim paneli ayrı bir paket olarak yüklenir (App.tsx'te lazy); mağaza ziyaretçileri bu kodu indirmez. */
export const AdminApp = () => (
  <Routes>
    <Route element={<AdminLayout />}>
      <Route index element={<DashboardPage />} />
      <Route path="urunler" element={<ProductsAdminPage />} />
      <Route path="urunler/:productId" element={<ProductEditPage />} />
      <Route path="siparisler" element={<OrdersAdminPage />} />
      <Route path="siparisler/:orderId" element={<OrderDetailPage />} />
      <Route path="kullanicilar" element={<UsersAdminPage />} />
      <Route path="denetim" element={<AuditLogPage />} />
      <Route path="*" element={<NotFoundPage />} />
    </Route>
  </Routes>
)
