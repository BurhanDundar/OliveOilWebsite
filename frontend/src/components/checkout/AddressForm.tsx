import { useState, type FormEvent } from 'react'
import { ApiError, getErrorMessage } from '../../api/ApiError'
import type { ShippingAddress } from '../../types/order'
import { validateAddress, type AddressErrors } from '../../utils/addressValidation'
import { FormField } from '../auth/FormField'
import { Button } from '../ui/Button'
import './AddressForm.css'

interface AddressFormProps {
  initialFullName: string
  onSubmit: (address: ShippingAddress) => Promise<void>
}

/** Sunucu alan hataları "shippingAddress.phone" biçimindedir; alan adına indirgenir. */
const toFieldErrors = (serverErrors: Record<string, string>): AddressErrors =>
  Object.fromEntries(Object.entries(serverErrors).map(([key, message]) => [key.split('.').pop(), message]))

export const AddressForm = ({ initialFullName, onSubmit }: AddressFormProps) => {
  const [address, setAddress] = useState<ShippingAddress>({
    fullName: initialFullName,
    phone: '',
    city: '',
    district: '',
    addressLine: '',
    postalCode: '',
  })
  const [errors, setErrors] = useState<AddressErrors>({})
  const [formError, setFormError] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)

  const bind = (field: keyof ShippingAddress) => ({
    value: address[field],
    error: errors[field],
    onChange: (event: { target: { value: string } }) => setAddress({ ...address, [field]: event.target.value }),
  })

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault()
    const found = validateAddress(address)
    setErrors(found)
    setFormError('')
    if (Object.keys(found).length > 0) return

    setIsSubmitting(true)
    try {
      await onSubmit(address)
    } catch (error) {
      setFormError(getErrorMessage(error))
      if (error instanceof ApiError) setErrors(toFieldErrors(error.fieldErrors))
      setIsSubmitting(false)
    }
  }

  return (
    <form id="checkout-form" className="address-form" onSubmit={handleSubmit} noValidate>
      <h2>Teslimat Bilgileri</h2>
      <FormField id="ship-full-name" label="Ad Soyad" autoComplete="name" {...bind('fullName')} />
      <FormField id="ship-phone" label="Telefon" type="tel" autoComplete="tel" {...bind('phone')} />
      <div className="address-form__row">
        <FormField id="ship-city" label="Şehir" autoComplete="address-level1" {...bind('city')} />
        <FormField id="ship-district" label="İlçe" autoComplete="address-level2" {...bind('district')} />
      </div>
      <FormField id="ship-address" label="Adres" autoComplete="street-address" {...bind('addressLine')} />
      <FormField
        id="ship-postal-code"
        label="Posta Kodu (isteğe bağlı)"
        inputMode="numeric"
        autoComplete="postal-code"
        {...bind('postalCode')}
      />
      <p className="address-form__error" role="alert">
        {formError}
      </p>
      <Button type="submit" disabled={isSubmitting}>
        {isSubmitting ? 'Ödemeye yönlendiriliyor…' : 'Siparişi Oluştur ve Öde'}
      </Button>
    </form>
  )
}
