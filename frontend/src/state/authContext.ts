import { createContext } from 'react'
import type { Credentials, RegistrationData, User } from '../types/auth'

export interface AuthContextValue {
  user: User | null
  /** Sayfa açılışında oturum geri yüklenirken 'loading'. */
  status: 'loading' | 'ready'
  login: (credentials: Credentials) => Promise<void>
  register: (data: RegistrationData) => Promise<void>
  logout: () => Promise<void>
}

export const AuthContext = createContext<AuthContextValue | null>(null)
