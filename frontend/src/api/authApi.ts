import type { Credentials, RegistrationData, User } from '../types/auth'
import { ApiError } from './ApiError'
import { apiRequest } from './httpClient'

const SESSION_HINT_KEY = 'zeytinova-session'

/*
 * Oturum çerezi HttpOnly olduğu için JS göremez. Bu ipucu yalnızca "daha önce giriş yapıldı mı?"
 * bilgisini tutar; misafir ziyaretçilerde gereksiz /me ve /refresh isteklerini önler. Güvenlik sağlamaz.
 */
const setSessionHint = (active: boolean) => {
  try {
    if (active) localStorage.setItem(SESSION_HINT_KEY, '1')
    else localStorage.removeItem(SESSION_HINT_KEY)
  } catch {
    // Depolama kapalı olabilir; oturum yine de çalışır.
  }
}

const hasSessionHint = () => {
  try {
    return localStorage.getItem(SESSION_HINT_KEY) === '1'
  } catch {
    return false
  }
}

const isUnauthorized = (error: unknown) => error instanceof ApiError && error.status === 401

export const login = async (credentials: Credentials) => {
  const user = await apiRequest<User>('/api/v1/auth/login', { method: 'POST', body: credentials })
  setSessionHint(true)
  return user
}

export const register = async (data: RegistrationData) => {
  const user = await apiRequest<User>('/api/v1/auth/register', { method: 'POST', body: data })
  setSessionHint(true)
  return user
}

export const logout = async () => {
  setSessionHint(false)
  await apiRequest<void>('/api/v1/auth/logout', { method: 'POST' })
}

/** Sayfa yenilendiğinde oturumu geri yükler; access token bitmişse refresh ile yeniler. */
export const restoreSession = async (): Promise<User | null> => {
  if (!hasSessionHint()) return null
  try {
    return await apiRequest<User>('/api/v1/auth/me')
  } catch (error) {
    if (!isUnauthorized(error)) throw error
  }
  try {
    return await apiRequest<User>('/api/v1/auth/refresh', { method: 'POST' })
  } catch (error) {
    if (!isUnauthorized(error)) throw error
    setSessionHint(false)
    return null
  }
}
