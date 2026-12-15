import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import { Link } from 'react-router-dom'
import { ToastContext, type ToastContextValue, type ToastKind } from './toastContext'
import './Toast.css'

const TOAST_DURATION_MS = 3500

interface Toast {
  id: number
  message: string
  kind: ToastKind
}

export const ToastProvider = ({ children }: { children: ReactNode }) => {
  const [toast, setToast] = useState<Toast | null>(null)

  const showToast = useCallback((message: string, kind: ToastKind = 'success') => setToast({ id: Date.now(), message, kind }), [])
  const value = useMemo<ToastContextValue>(() => ({ showToast }), [showToast])

  useEffect(() => {
    if (!toast) return
    const timer = window.setTimeout(() => setToast(null), TOAST_DURATION_MS)
    return () => window.clearTimeout(timer)
  }, [toast])

  return (
    <ToastContext value={value}>
      {children}
      <div className="toast-region" role="status" aria-live="polite">
        {toast && (
          <div className={`toast toast--${toast.kind}`} key={toast.id}>
            <span>{toast.message}</span>
            {toast.kind === 'success' && (
              <Link to="/cart" className="toast__link">
                Sepete git
              </Link>
            )}
          </div>
        )}
      </div>
    </ToastContext>
  )
}
