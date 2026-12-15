const formatter = new Intl.NumberFormat('tr-TR', { style: 'currency', currency: 'TRY' })

/** Yönetimde kuruşlar da görünür (mağazadaki formatPrice kuruşu gizler). */
export const formatMoney = (amount: number) => formatter.format(amount)
