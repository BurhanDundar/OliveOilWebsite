import { ApiError } from './ApiError'

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? ''
const CSRF_COOKIE = 'XSRF-TOKEN'
const CSRF_HEADER = 'X-XSRF-TOKEN'
const AUTH_PATH_PREFIX = '/api/v1/auth/'
const SESSION_EXPIRED_MESSAGE = 'Oturumunuzun süresi doldu. Lütfen tekrar giriş yapın.'
const NETWORK_ERROR_MESSAGE = 'Sunucuya ulaşılamadı. Lütfen bağlantınızı kontrol edip tekrar deneyin.'

interface RequestOptions {
  method?: 'GET' | 'POST' | 'PUT' | 'PATCH' | 'DELETE'
  body?: unknown
}

let onSessionExpired: () => void = () => {}

/** Oturum yenilenemediğinde (refresh token süresi dolmuş) arayüzün oturumu kapatması için çağrılır. */
export const setSessionExpiredHandler = (handler: () => void) => {
  onSessionExpired = handler
}

const readCookie = (name: string) => {
  const entry = document.cookie.split('; ').find((cookie) => cookie.startsWith(`${name}=`))
  return entry ? decodeURIComponent(entry.slice(name.length + 1)) : null
}

/** Sunucu her yanıtta XSRF-TOKEN çerezi verir; henüz yoksa hafif bir istekle alınır. */
const getCsrfToken = async () => {
  if (!readCookie(CSRF_COOKIE)) {
    await fetch(`${API_BASE_URL}/api/v1/auth/me`, { credentials: 'include' })
  }
  return readCookie(CSRF_COOKIE)
}

const send = async (path: string, { method = 'GET', body }: RequestOptions): Promise<Response> => {
  const headers: Record<string, string> = {}
  const isFormData = body instanceof FormData // dosya yüklemede tarayıcı sınır (boundary) ile Content-Type'ı kendisi ekler
  if (body !== undefined && !isFormData) headers['Content-Type'] = 'application/json'
  if (method !== 'GET') {
    const token = await getCsrfToken()
    if (token) headers[CSRF_HEADER] = token
  }

  try {
    return await fetch(`${API_BASE_URL}${path}`, {
      method,
      headers,
      credentials: 'include',
      body: body === undefined || isFormData ? (body as FormData | undefined) : JSON.stringify(body),
    })
  } catch {
    throw new ApiError(0, NETWORK_ERROR_MESSAGE)
  }
}

// Aynı anda gelen birden fazla 401 için tek bir yenileme isteği yapılır.
let refreshInFlight: Promise<boolean> | null = null

const refreshSession = () => {
  refreshInFlight ??= send('/api/v1/auth/refresh', { method: 'POST' })
    .then((response) => response.ok)
    .catch(() => false)
    .finally(() => {
      refreshInFlight = null
    })
  return refreshInFlight
}

const toApiError = async (response: Response) => {
  const problem = await response.json().catch(() => null)
  const message = typeof problem?.detail === 'string' ? problem.detail : 'İşlem tamamlanamadı. Lütfen tekrar deneyin.'
  return new ApiError(response.status, message, problem?.errors ?? {})
}

export const apiRequest = async <T>(path: string, options: RequestOptions = {}): Promise<T> => {
  let response = await send(path, options)

  // Access token (15 dk) bitmişse sessizce yenileyip isteği bir kez tekrar dener.
  if (response.status === 401 && !path.startsWith(AUTH_PATH_PREFIX)) {
    if (await refreshSession()) {
      response = await send(path, options)
    } else {
      onSessionExpired()
      throw new ApiError(401, SESSION_EXPIRED_MESSAGE)
    }
  }

  if (!response.ok) throw await toApiError(response)
  return (response.status === 204 ? undefined : await response.json()) as T
}
