import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { AuthForm, type AuthMode } from '../components/auth/AuthForm'
import { Container } from '../components/ui/Container'
import { useAuth } from '../state/useAuth'
import './AuthPage.css'

const COPY: Record<AuthMode, { title: string; switchText: string; switchLabel: string; switchTo: string }> = {
  login: { title: 'Giriş Yap', switchText: 'Hesabınız yok mu?', switchLabel: 'Kayıt Ol', switchTo: '/kayit' },
  register: { title: 'Kayıt Ol', switchText: 'Zaten hesabınız var mı?', switchLabel: 'Giriş Yap', switchTo: '/giris' },
}

/** Girişe yönlendiren sayfa (ör. /checkout) state.from ile belirtilmişse oraya, yoksa hesaba döner. */
const useRedirectTarget = () => {
  const { state } = useLocation()
  return typeof state?.from === 'string' && state.from.startsWith('/') ? state.from : '/hesabim'
}

export const AuthPage = ({ mode }: { mode: AuthMode }) => {
  const { user } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const redirectTo = useRedirectTarget()
  const copy = COPY[mode]

  if (user) return <Navigate to={redirectTo} replace />

  return (
    <Container className="auth-page">
      <h1>{copy.title}</h1>
      <AuthForm mode={mode} onSuccess={() => navigate(redirectTo)} />
      <p className="auth-page__switch">
        {copy.switchText} <Link to={copy.switchTo} state={location.state}>{copy.switchLabel}</Link>
      </p>
    </Container>
  )
}
