import { describe, expect, it } from 'vitest'
import { formatPrice } from './formatPrice'

describe('formatPrice', () => {
  it('formats Turkish lira with thousands separator and no decimals', () => {
    expect(formatPrice(3446)).toMatch(/^₺3\.446$/)
  })

  it('formats small amounts', () => {
    expect(formatPrice(749)).toBe('₺749')
  })
})
