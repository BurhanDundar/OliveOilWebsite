import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { ApiError } from './ApiError'
import { apiRequest, setSessionExpiredHandler } from './httpClient'

const json = (status: number, body: unknown = {}) => new Response(JSON.stringify(body), { status })

type Handler = (path: string, init: RequestInit) => Response
let handler: Handler
const calls: { path: string; init: RequestInit }[] = []

const headerOf = (init: RequestInit, name: string) => (init.headers as Record<string, string>)[name]

beforeEach(() => {
  calls.length = 0
  vi.stubGlobal('document', { cookie: 'XSRF-TOKEN=csrf-123' })
  vi.stubGlobal(
    'fetch',
    vi.fn(async (url: string, init: RequestInit = {}) => {
      calls.push({ path: url, init })
      return handler(url, init)
    }),
  )
})

afterEach(() => {
  vi.unstubAllGlobals()
  setSessionExpiredHandler(() => {})
})

describe('apiRequest', () => {
  it('sends credentials and no CSRF header on GET', async () => {
    handler = () => json(200, { ok: true })
    await expect(apiRequest('/api/v1/products')).resolves.toEqual({ ok: true })
    expect(calls[0].init.credentials).toBe('include')
    expect(headerOf(calls[0].init, 'X-XSRF-TOKEN')).toBeUndefined()
  })

  it('adds the CSRF header from the cookie on writes and serializes the body', async () => {
    handler = () => json(200)
    await apiRequest('/api/v1/cart/items', { method: 'POST', body: { quantity: 1 } })
    expect(headerOf(calls[0].init, 'X-XSRF-TOKEN')).toBe('csrf-123')
    expect(headerOf(calls[0].init, 'Content-Type')).toBe('application/json')
    expect(calls[0].init.body).toBe('{"quantity":1}')
  })

  it('returns undefined for 204 responses', async () => {
    handler = () => new Response(null, { status: 204 })
    await expect(apiRequest('/api/v1/auth/logout', { method: 'POST' })).resolves.toBeUndefined()
  })

  it('turns problem+json into an ApiError with field errors', async () => {
    handler = () => json(400, { detail: 'Girilen bilgiler geçersiz.', errors: { email: 'Hatalı' } })
    const error = await apiRequest('/api/v1/auth/register', { method: 'POST', body: {} }).catch((e) => e)
    expect(error).toBeInstanceOf(ApiError)
    expect(error).toMatchObject({ status: 400, message: 'Girilen bilgiler geçersiz.', fieldErrors: { email: 'Hatalı' } })
  })

  it('reports network failures as ApiError status 0', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('failed')))
    await expect(apiRequest('/api/v1/products')).rejects.toMatchObject({ status: 0 })
  })

  it('refreshes the session once on 401 and retries the request', async () => {
    let cartAttempts = 0
    handler = (path) => {
      if (path.endsWith('/auth/refresh')) return json(200)
      return ++cartAttempts === 1 ? json(401) : json(200, { items: [] })
    }
    await expect(apiRequest('/api/v1/cart')).resolves.toEqual({ items: [] })
    expect(calls.map((call) => call.path)).toEqual(['/api/v1/cart', '/api/v1/auth/refresh', '/api/v1/cart'])
  })

  it('shares a single refresh between concurrent 401s', async () => {
    const attempts = new Map<string, number>()
    handler = (path) => {
      if (path.endsWith('/auth/refresh')) return json(200)
      attempts.set(path, (attempts.get(path) ?? 0) + 1)
      return attempts.get(path) === 1 ? json(401) : json(200)
    }
    await Promise.all([apiRequest('/api/v1/cart'), apiRequest('/api/v1/orders')])
    expect(calls.filter((call) => call.path.endsWith('/auth/refresh'))).toHaveLength(1)
  })

  it('signals session expiry when refresh fails', async () => {
    const onExpired = vi.fn()
    setSessionExpiredHandler(onExpired)
    handler = () => json(401)
    await expect(apiRequest('/api/v1/cart')).rejects.toMatchObject({ status: 401, message: expect.stringContaining('süresi doldu') })
    expect(onExpired).toHaveBeenCalledOnce()
  })

  it('does not try to refresh for auth endpoints (e.g. wrong password)', async () => {
    handler = () => json(401, { detail: 'E-posta veya parola hatalı.' })
    await expect(apiRequest('/api/v1/auth/login', { method: 'POST', body: {} })).rejects.toMatchObject({
      message: 'E-posta veya parola hatalı.',
    })
    expect(calls).toHaveLength(1)
  })
})
