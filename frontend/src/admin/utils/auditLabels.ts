export const auditActionLabels: Record<string, string> = {
  USER_ENABLED: 'Kullanıcı etkinleştirildi',
  USER_DISABLED: 'Kullanıcı devre dışı bırakıldı',
  USER_ROLE_CHANGED: 'Kullanıcı rolü değişti',
  PRODUCT_CREATED: 'Ürün oluşturuldu',
  PRODUCT_UPDATED: 'Ürün güncellendi',
  PRODUCT_STATUS_CHANGED: 'Ürün durumu değişti',
  PRODUCT_STOCK_ADJUSTED: 'Stok düzeltildi',
  PRODUCT_IMAGE_ADDED: 'Ürün görseli eklendi',
  PRODUCT_IMAGE_REMOVED: 'Ürün görseli silindi',
  ORDER_STATUS_CHANGED: 'Sipariş durumu değişti',
  ORDER_NOTE_UPDATED: 'Sipariş notu güncellendi',
}

export const auditEntityLabels: Record<string, string> = {
  USER: 'Kullanıcı',
  PRODUCT: 'Ürün',
  ORDER: 'Sipariş',
}

/** Kaydın ilgili olduğu yönetim ekranının adresi (varsa). */
export const auditEntityPath = (entityType: string, entityId: string) => {
  if (entityType === 'PRODUCT') return `/admin/urunler/${entityId}`
  if (entityType === 'ORDER') return `/admin/siparisler/${entityId}`
  return null
}
