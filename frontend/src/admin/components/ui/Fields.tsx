import type { ReactNode, SelectHTMLAttributes, TextareaHTMLAttributes } from 'react'
import './Fields.css'

interface BaseProps {
  id: string
  label: string
  error?: string
  hint?: string
}

const describe = (id: string, error?: string, hint?: string) =>
  [hint && `${id}-hint`, error && `${id}-error`].filter(Boolean).join(' ') || undefined

const Wrapper = ({ id, label, error, hint, children }: BaseProps & { children: ReactNode }) => (
  <div className="admin-field">
    <label htmlFor={id}>{label}</label>
    {children}
    {hint && (
      <p id={`${id}-hint`} className="admin-field__hint">
        {hint}
      </p>
    )}
    {error && (
      <p id={`${id}-error`} className="admin-field__error">
        {error}
      </p>
    )}
  </div>
)

export const SelectField = ({
  id,
  label,
  error,
  hint,
  children,
  ...rest
}: BaseProps & SelectHTMLAttributes<HTMLSelectElement>) => (
  <Wrapper id={id} label={label} error={error} hint={hint}>
    <select id={id} aria-invalid={Boolean(error)} aria-describedby={describe(id, error, hint)} {...rest}>
      {children}
    </select>
  </Wrapper>
)

export const TextAreaField = ({
  id,
  label,
  error,
  hint,
  ...rest
}: BaseProps & TextareaHTMLAttributes<HTMLTextAreaElement>) => (
  <Wrapper id={id} label={label} error={error} hint={hint}>
    <textarea id={id} aria-invalid={Boolean(error)} aria-describedby={describe(id, error, hint)} {...rest} />
  </Wrapper>
)

export const CheckboxField = ({
  id,
  label,
  checked,
  onChange,
}: {
  id: string
  label: string
  checked: boolean
  onChange: (checked: boolean) => void
}) => (
  <label className="admin-checkbox" htmlFor={id}>
    <input id={id} type="checkbox" checked={checked} onChange={(event) => onChange(event.target.checked)} />
    {label}
  </label>
)
