import { useEffect, useMemo, useState, type ReactNode } from 'react'
import * as authApi from '../api/authApi'
import { setSessionExpiredHandler } from '../api/httpClient'
import type { User } from '../types/auth'
import { AuthContext, type AuthContextValue } from './authContext'

export const AuthProvider = ({ children }: { children: ReactNode }) => {
  const [user, setUser] = useState<User | null>(null)
  const [status, setStatus] = useState<AuthContextValue['status']>('loading')

  useEffect(() => {
    authApi
      .restoreSession()
      .then(setUser)
      .catch(() => setUser(null))
      .finally(() => setStatus('ready'))
  }, [])

  useEffect(() => {
    setSessionExpiredHandler(() => setUser(null))
  }, [])

  const value = useMemo<AuthContextValue>(
    () => ({
      user,
      status,
      login: async (credentials) => setUser(await authApi.login(credentials)),
      register: async (data) => setUser(await authApi.register(data)),
      logout: async () => {
        setUser(null)
        await authApi.logout().catch(() => {})
      },
    }),
    [user, status],
  )

  return <AuthContext value={value}>{children}</AuthContext>
}
