import { useState, type FormEvent } from 'react'
import { Button } from '../ui/Button'
import './NewsletterForm.css'

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

type Status = { kind: 'idle' } | { kind: 'error' | 'success'; message: string }

/** Şimdilik yalnızca doğrulama ve geri bildirim yapar; kayıt işlemi backend ile bağlanacak. */
export const NewsletterForm = () => {
  const [email, setEmail] = useState('')
  const [status, setStatus] = useState<Status>({ kind: 'idle' })

  const handleSubmit = (event: FormEvent) => {
    event.preventDefault()
    if (!EMAIL_PATTERN.test(email.trim())) {
      setStatus({ kind: 'error', message: 'Lütfen geçerli bir e-posta adresi girin.' })
      return
    }
    setEmail('')
    setStatus({ kind: 'success', message: 'Teşekkürler! Bültenimize abone oldunuz.' })
  }

  return (
    <form className="newsletter-form" onSubmit={handleSubmit} noValidate>
      <label className="visually-hidden" htmlFor="newsletter-email">
        E-posta adresi
      </label>
      <div className="newsletter-form__row">
        <input
          id="newsletter-email"
          type="email"
          value={email}
          placeholder="E-posta adresiniz"
          aria-invalid={status.kind === 'error'}
          aria-describedby="newsletter-status"
          onChange={(event) => setEmail(event.target.value)}
        />
        <Button type="submit">Abone Ol</Button>
      </div>
      <p id="newsletter-status" className={`newsletter-form__status newsletter-form__status--${status.kind}`} role="status">
        {status.kind !== 'idle' && status.message}
      </p>
    </form>
  )
}
