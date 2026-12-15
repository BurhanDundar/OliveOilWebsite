import { useEffect, useState } from 'react'

/** Kullanıcı yazmayı bıraktıktan sonra değeri günceller; her tuşta istek atılmasını önler. */
export const useDebouncedValue = <T,>(value: T, delayMs = 300) => {
  const [debounced, setDebounced] = useState(value)
  useEffect(() => {
    const timer = setTimeout(() => setDebounced(value), delayMs)
    return () => clearTimeout(timer)
  }, [value, delayMs])
  return debounced
}
