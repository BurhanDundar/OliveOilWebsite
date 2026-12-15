import type { RegistrationData } from '../types/auth'

export type FieldErrors = Partial<Record<keyof RegistrationData, string>>

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
export const PASSWORD_MIN_LENGTH = 10
const PASSWORD_MAX_LENGTH = 72

/** Sunucu doğrulamasının ön kontrolü: hızlı geri bildirim içindir, güvenlik sunucudadır. */
export const validateLogin = ({ email, password }: Pick<RegistrationData, 'email' | 'password'>): FieldErrors => ({
  ...(EMAIL_PATTERN.test(email.trim()) ? {} : { email: 'Geçerli bir e-posta adresi girin.' }),
  ...(password ? {} : { password: 'Parolanızı girin.' }),
})

export const validateRegistration = (data: RegistrationData): FieldErrors => ({
  ...(data.fullName.trim().length >= 2 ? {} : { fullName: 'Ad soyad en az 2 karakter olmalıdır.' }),
  ...validateLogin(data),
  ...(data.password.length >= PASSWORD_MIN_LENGTH && data.password.length <= PASSWORD_MAX_LENGTH
    ? {}
    : { password: `Parola ${PASSWORD_MIN_LENGTH}-${PASSWORD_MAX_LENGTH} karakter arasında olmalıdır.` }),
})
