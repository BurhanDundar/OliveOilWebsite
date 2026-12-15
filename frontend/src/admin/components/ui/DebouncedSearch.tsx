import { useEffect, useState } from 'react'
import { FormField } from '../../../components/auth/FormField'
import { useDebouncedValue } from '../../hooks/useDebouncedValue'

interface DebouncedSearchProps {
  id: string
  label: string
  placeholder?: string
  /** URL'deki güncel değer. */
  value: string
  onCommit: (value: string) => void
}

/** Yazarken yerel durumu günceller, yazmayı bırakınca değeri (URL'ye) bildirir. */
export const DebouncedSearch = ({ id, label, placeholder, value, onCommit }: DebouncedSearchProps) => {
  const [text, setText] = useState(value)
  const debounced = useDebouncedValue(text)

  useEffect(() => {
    if (debounced !== value) onCommit(debounced)
    // yalnızca yazılan değer değişince bildirilir
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [debounced])

  return (
    <FormField id={id} label={label} type="search" placeholder={placeholder} value={text} onChange={(event) => setText(event.target.value)} />
  )
}
