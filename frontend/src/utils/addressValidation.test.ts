import { describe, expect, it } from 'vitest'
import type { ShippingAddress } from '../types/order'
import { validateAddress } from './addressValidation'

const valid: ShippingAddress = {
  fullName: 'Şerife Test',
  phone: '0532 123 45 67',
  city: 'İzmir',
  district: 'Urla',
  addressLine: 'Zeytin Sokak No: 5 Daire: 2',
  postalCode: '35430',
}

describe('validateAddress', () => {
  it('accepts a complete address', () => {
    expect(validateAddress(valid)).toEqual({})
  })

  it('treats postal code as optional but validates it when present', () => {
    expect(validateAddress({ ...valid, postalCode: '' })).toEqual({})
    expect(validateAddress({ ...valid, postalCode: '12' }).postalCode).toBeDefined()
  })

  it.each(['abc', '123', '+90 532 123 45 67 89 00'])('rejects phone "%s"', (phone) => {
    expect(validateAddress({ ...valid, phone }).phone).toBeDefined()
  })

  it('accepts an international phone with plus sign', () => {
    expect(validateAddress({ ...valid, phone: '+90 532 123 45 67' }).phone).toBeUndefined()
  })

  it('requires non-blank name, city and district', () => {
    const errors = validateAddress({ ...valid, fullName: ' ', city: '', district: '  ' })
    expect(Object.keys(errors).sort()).toEqual(['city', 'district', 'fullName'])
  })

  it('enforces address line length 10-300', () => {
    expect(validateAddress({ ...valid, addressLine: 'kısa' }).addressLine).toBeDefined()
    expect(validateAddress({ ...valid, addressLine: 'a'.repeat(301) }).addressLine).toBeDefined()
  })
})
