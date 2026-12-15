import { Link, NavLink, Navigate, Outlet } from 'react-router-dom'
import { Button } from '../../../components/ui/Button'
import { useAuth } from '../../../state/useAuth'
import './AdminLayout.css'

const navItems = [
  { to: '/admin', label: 'Genel Bakış', end: true },
  { to: '/admin/siparisler', label: 'Siparişler', end: false },
  { to: '/admin/urunler', label: 'Ürünler', end: false },
  { to: '/admin/kullanicilar', label: 'Kullanıcılar', end: false },
  { to: '/admin/denetim', label: 'Denetim Kaydı', end: false },
]

/** Yalnızca ADMIN rolü girebilir. Bu denetim kullanıcı deneyimi içindir; asıl yetkilendirme API'dedir. */
export const AdminLayout = () => {
  const { user, status, logout } = useAuth()

  if (status === 'loading') return <p role="status" className="admin-layout__notice">Yükleniyor…</p>
  if (!user) return <Navigate to="/giris" replace />
  if (user.role !== 'ADMIN') {
    return (
      <div className="admin-layout__notice" role="alert">
        <h1>Erişim yok</h1>
        <p>Bu alan yalnızca yöneticiler içindir.</p>
        <Link to="/">Mağazaya dön</Link>
      </div>
    )
  }

  return (
    <div className="admin-layout">
      <aside className="admin-layout__sidebar">
        <Link to="/admin" className="admin-layout__brand">
          Yönetim Paneli
        </Link>
        <nav aria-label="Yönetim menüsü">
          {navItems.map(({ to, label, end }) => (
            <NavLink key={to} to={to} end={end}>
              {label}
            </NavLink>
          ))}
        </nav>
        <div className="admin-layout__account">
          <span>{user.fullName}</span>
          <Link to="/">Mağazayı görüntüle</Link>
          <Button variant="outline" onClick={logout}>
            Çıkış Yap
          </Button>
        </div>
      </aside>
      <main className="admin-layout__content">
        <Outlet />
      </main>
    </div>
  )
}
