const formatter = new Intl.DateTimeFormat('tr-TR', { dateStyle: 'long', timeStyle: 'short' })

export const formatDate = (isoDate: string) => formatter.format(new Date(isoDate))
