import { useState, type FormEvent } from 'react'
import { ApiError, getErrorMessage } from '../../api/ApiError'
import { useAuth } from '../../state/useAuth'
import {
  PASSWORD_MIN_LENGTH,
  validateLogin,
  validateRegistration,
  type FieldErrors,
} from '../../utils/authValidation'
import { Button } from '../ui/Button'
import { FormField } from './FormField'
import './AuthForm.css'

export type AuthMode = 'login' | 'register'

interface AuthFormProps {
  mode: AuthMode
  onSuccess: () => void
}

/** Giriş ve kayıt aynı formu paylaşır; kayıtta yalnızca "Ad soyad" alanı eklenir. */
export const AuthForm = ({ mode, onSuccess }: AuthFormProps) => {
  const { login, register } = useAuth()
  const isRegister = mode === 'register'
  const [fullName, setFullName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [fieldErrors, setFieldErrors] = useState<FieldErrors>({})
  const [formError, setFormError] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault()
    const data = { fullName, email: email.trim(), password }
    const errors = isRegister ? validateRegistration(data) : validateLogin(data)
    setFieldErrors(errors)
    setFormError('')
    if (Object.keys(errors).length > 0) return

    setIsSubmitting(true)
    try {
      await (isRegister ? register(data) : login({ email: data.email, password }))
      onSuccess()
    } catch (error) {
      setFormError(getErrorMessage(error))
      if (error instanceof ApiError) setFieldErrors(error.fieldErrors)
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <form className="auth-form" onSubmit={handleSubmit} noValidate>
      {isRegister && (
        <FormField
          id="auth-full-name"
          label="Ad Soyad"
          autoComplete="name"
          value={fullName}
          error={fieldErrors.fullName}
          onChange={(event) => setFullName(event.target.value)}
        />
      )}
      <FormField
        id="auth-email"
        label="E-posta"
        type="email"
        autoComplete="email"
        value={email}
        error={fieldErrors.email}
        onChange={(event) => setEmail(event.target.value)}
      />
      <FormField
        id="auth-password"
        label="Parola"
        type="password"
        autoComplete={isRegister ? 'new-password' : 'current-password'}
        value={password}
        error={fieldErrors.password}
        hint={isRegister ? `En az ${PASSWORD_MIN_LENGTH} karakter.` : undefined}
        onChange={(event) => setPassword(event.target.value)}
      />
      <p className="auth-form__error" role="alert">
        {formError}
      </p>
      <Button type="submit" disabled={isSubmitting}>
        {isSubmitting ? 'Lütfen bekleyin…' : isRegister ? 'Kayıt Ol' : 'Giriş Yap'}
      </Button>
    </form>
  )
}
