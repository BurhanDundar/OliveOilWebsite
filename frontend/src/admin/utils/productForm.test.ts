import { describe, expect, it } from 'vitest'
import { emptyProductForm, parseHighlights, parseMoney, toProductRequest, validateProductForm } from './productForm'

const valid = { ...emptyProductForm, name: 'Test', shortDescription: 'Kısa', price: '749,50' }

describe('parseMoney', () => {
  it('virgül ve noktayı kabul eder', () => {
    expect(parseMoney('749,50')).toBe(749.5)
    expect(parseMoney('749.5')).toBe(749.5)
    expect(parseMoney(' 10 ')).toBe(10)
  })

  it('geçersiz girdiyi reddeder', () => {
    ;['', 'abc', '1,234', '-5', '1.2.3'].forEach((text) => expect(parseMoney(text)).toBeNaN())
  })
})

describe('parseHighlights', () => {
  it('boş satırları atar ve kırpar', () => {
    expect(parseHighlights(' Soğuk sıkım \n\n  Cam şişe\n')).toEqual(['Soğuk sıkım', 'Cam şişe'])
  })
})

describe('validateProductForm', () => {
  it('geçerli formda hata yoktur', () => {
    expect(validateProductForm(valid, true)).toEqual({})
  })

  it('zorunlu alanları ve fiyatı denetler', () => {
    const errors = validateProductForm({ ...emptyProductForm }, true)
    expect(Object.keys(errors).sort()).toEqual(['name', 'price', 'shortDescription'])
  })

  it('eski fiyat güncel fiyattan yüksek olmalıdır', () => {
    expect(validateProductForm({ ...valid, compareAtPrice: '700' }, true).compareAtPrice).toBeDefined()
    expect(validateProductForm({ ...valid, compareAtPrice: '800' }, true).compareAtPrice).toBeUndefined()
  })

  it('başlangıç stoğu yalnızca yeni üründe denetlenir', () => {
    const bad = { ...valid, initialStock: 'x' }
    expect(validateProductForm(bad, true).initialStock).toBeDefined()
    expect(validateProductForm(bad, false).initialStock).toBeUndefined()
  })

  it('geçersiz SKU ve 10’dan fazla özelliği reddeder', () => {
    expect(validateProductForm({ ...valid, sku: '!!' }, true).sku).toBeDefined()
    expect(validateProductForm({ ...valid, highlights: 'a\n'.repeat(11) }, true).highlights).toBeDefined()
  })
})

describe('toProductRequest', () => {
  it('değerleri sayıya çevirir; boş alanlar null/undefined olur', () => {
    expect(toProductRequest({ ...valid, initialStock: '12' }, true)).toMatchObject({
      price: 749.5,
      compareAtPrice: null,
      sku: undefined,
      description: null,
      initialStock: 12,
      lowStockThreshold: 5,
    })
  })

  it('güncellemede initialStock gönderilmez', () => {
    expect(toProductRequest(valid, false)).not.toHaveProperty('initialStock')
  })
})
