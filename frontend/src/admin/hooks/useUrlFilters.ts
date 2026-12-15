import { useSearchParams } from 'react-router-dom'

type Filters<K extends string> = Record<K, string> & { page: number }

/**
 * Liste filtrelerini URL'de tutar: yenileme, geri dönme ve bağlantı paylaşma aynı listeyi gösterir.
 * Varsayılan değerler adreste yer almaz. Filtre değişince sayfa başa döner.
 */
export const useUrlFilters = <K extends string>(defaults: Record<K, string>) => {
  const [params, setParams] = useSearchParams()
  const keys = Object.keys(defaults) as K[]

  const page = Number(params.get('page'))
  const filters = {
    ...Object.fromEntries(keys.map((key) => [key, params.get(key) ?? defaults[key]])),
    page: Number.isInteger(page) && page > 0 ? page : 0,
  } as Filters<K>

  const update = (patch: Partial<Filters<K>>) =>
    setParams(
      (current) => {
        const next = new URLSearchParams()
        const merged = { ...Object.fromEntries(keys.map((key) => [key, current.get(key) ?? defaults[key]])), page: 0, ...patch }
        keys.forEach((key) => {
          const value = String(merged[key]).trim()
          if (value && value !== defaults[key]) next.set(key, value)
        })
        if (merged.page > 0) next.set('page', String(merged.page))
        return next
      },
      { replace: true },
    )

  return { filters, update, queryKey: params.toString() }
}
