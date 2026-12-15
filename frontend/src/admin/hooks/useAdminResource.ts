import { useCallback, useEffect, useRef, useState } from 'react'
import { getErrorMessage } from '../../api/ApiError'

interface Loaded<T> {
  /** Bu sonucun hangi anahtar/sürüm için yüklendiği; güncel anahtarla uyuşmuyorsa "yükleniyor" sayılır. */
  requestKey: string
  data: T | null
  error: string
}

/**
 * Bir yönetim ekranının verisini yükler. Anahtar (key) değişince yeniden yükler, geç gelen eski yanıtı yok sayar.
 * Yükleme sırasında önceki veri (varsa) görünmeye devam eder; ekran zıplamaz.
 */
export const useAdminResource = <T,>(load: () => Promise<T>, key: string) => {
  const [version, setVersion] = useState(0)
  const [loaded, setLoaded] = useState<Loaded<T>>({ requestKey: '', data: null, error: '' })
  const loadRef = useRef(load)
  const requestKey = `${key}#${version}`

  useEffect(() => {
    loadRef.current = load
  })

  useEffect(() => {
    let active = true
    loadRef
      .current()
      .then((data) => active && setLoaded({ requestKey, data, error: '' }))
      .catch((error) => active && setLoaded((previous) => ({ ...previous, requestKey, error: getErrorMessage(error) })))
    return () => {
      active = false
    }
  }, [requestKey])

  const reload = useCallback(() => setVersion((current) => current + 1), [])
  const setData = useCallback((data: T) => setLoaded((previous) => ({ ...previous, data, error: '' })), [])

  const isCurrent = loaded.requestKey === requestKey
  const status = !isCurrent ? 'loading' : loaded.error ? 'error' : 'ready'
  return { status, data: loaded.data, error: isCurrent ? loaded.error : '', reload, setData } as const
}
