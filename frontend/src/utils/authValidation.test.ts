import { describe, expect, it } from 'vitest'
import { validateLogin, validateRegistration } from './authValidation'

const valid = { fullName: 'Şerife Test', email: 'a@b.com', password: 'correct-horse-battery' }

describe('validateLogin', () => {
  it('accepts a valid email and any non-empty password', () => {
    expect(validateLogin({ email: 'a@b.com', password: 'x' })).toEqual({})
  })

  it('rejects malformed email and empty password', () => {
    const errors = validateLogin({ email: 'not-an-email', password: '' })
    expect(errors.email).toBeDefined()
    expect(errors.password).toBeDefined()
  })
})

describe('validateRegistration', () => {
  it('accepts valid data', () => {
    expect(validateRegistration(valid)).toEqual({})
  })

  it.each([
    ['too short (9)', 'a'.repeat(9)],
    ['too long (73)', 'a'.repeat(73)],
  ])('rejects a password that is %s', (_label, password) => {
    expect(validateRegistration({ ...valid, password }).password).toBeDefined()
  })

  it('accepts password length boundaries 10 and 72', () => {
    expect(validateRegistration({ ...valid, password: 'a'.repeat(10) }).password).toBeUndefined()
    expect(validateRegistration({ ...valid, password: 'a'.repeat(72) }).password).toBeUndefined()
  })

  it('requires a name of at least two characters', () => {
    expect(validateRegistration({ ...valid, fullName: ' a ' }).fullName).toBeDefined()
  })
})
