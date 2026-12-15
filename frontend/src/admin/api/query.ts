/** Boş değerleri atarak sorgu dizesi üretir. */
export const toQueryString = (params: Record<string, string | number>) => {
  const search = new URLSearchParams()
  Object.entries(params).forEach(([key, value]) => {
    if (value !== '' && value !== undefined) search.set(key, String(value))
  })
  return search.toString()
}
