import type { ShippingAddress } from '../types/order'

export type AddressErrors = Partial<Record<keyof ShippingAddress, string>>

const PHONE_PATTERN = /^\+?[0-9 ]{10,17}$/
const POSTAL_CODE_PATTERN = /^[0-9]{5}$/

/** Sunucu kurallarının ön kontrolü (hızlı geri bildirim); asıl doğrulama sunucudadır. */
export const validateAddress = (address: ShippingAddress): AddressErrors => {
  const errors: AddressErrors = {}
  if (!address.fullName.trim()) errors.fullName = 'Ad soyad zorunludur.'
  if (!PHONE_PATTERN.test(address.phone.trim())) errors.phone = 'Geçerli bir telefon numarası girin.'
  if (!address.city.trim()) errors.city = 'Şehir zorunludur.'
  if (!address.district.trim()) errors.district = 'İlçe zorunludur.'
  const lineLength = address.addressLine.trim().length
  if (lineLength < 10 || lineLength > 300) errors.addressLine = 'Adres 10-300 karakter arasında olmalıdır.'
  if (address.postalCode.trim() && !POSTAL_CODE_PATTERN.test(address.postalCode.trim())) {
    errors.postalCode = 'Posta kodu 5 haneli olmalıdır.'
  }
  return errors
}
