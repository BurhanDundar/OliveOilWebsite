import { useState, type FormEvent } from 'react'
import { ApiError, getErrorMessage } from '../../../api/ApiError'
import { FormField } from '../../../components/auth/FormField'
import { Button } from '../../../components/ui/Button'
import { categories, volumes } from '../../../data/catalogOptions'
import type { AdminProduct, ProductRequest } from '../../types/adminProduct'
import {
  emptyProductForm,
  toFormValues,
  toProductRequest,
  validateProductForm,
  type ProductFormErrors,
  type ProductFormValues,
} from '../../utils/productForm'
import { CheckboxField, SelectField, TextAreaField } from '../ui/Fields'
import { Panel } from '../ui/Panel'
import './ProductForm.css'

interface ProductFormProps {
  /** Yoksa yeni ürün oluşturulur. */
  product?: AdminProduct
  onSubmit: (request: ProductRequest) => Promise<void>
}

export const ProductForm = ({ product, onSubmit }: ProductFormProps) => {
  const isNew = !product
  const [values, setValues] = useState<ProductFormValues>(product ? toFormValues(product) : emptyProductForm)
  const [errors, setErrors] = useState<ProductFormErrors>({})
  const [formError, setFormError] = useState('')
  const [isSaving, setIsSaving] = useState(false)

  const set = <K extends keyof ProductFormValues>(key: K, value: ProductFormValues[K]) =>
    setValues((current) => ({ ...current, [key]: value }))

  const text = (key: Exclude<keyof ProductFormValues, 'featured'>) => ({
    value: values[key],
    error: errors[key],
    onChange: (event: { target: { value: string } }) => set(key, event.target.value),
  })

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault()
    const validation = validateProductForm(values, isNew)
    setErrors(validation)
    setFormError('')
    if (Object.keys(validation).length > 0) return

    setIsSaving(true)
    try {
      await onSubmit(toProductRequest(values, isNew))
    } catch (error) {
      setFormError(getErrorMessage(error))
      if (error instanceof ApiError) setErrors(error.fieldErrors as ProductFormErrors)
    } finally {
      setIsSaving(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} noValidate>
      <Panel title="Ürün bilgileri">
        <div className="product-form__grid">
          <FormField id="pf-name" label="Ürün adı" {...text('name')} />
          <FormField id="pf-sku" label="SKU" hint="Boş bırakırsanız otomatik üretilir." {...text('sku')} />
          <SelectField id="pf-category" label="Kategori" {...text('category')}>
            {categories.map(({ id, label }) => (
              <option key={id} value={id}>
                {label}
              </option>
            ))}
          </SelectField>
          <SelectField id="pf-volume" label="Hacim" {...text('volume')}>
            {volumes.map((volume) => (
              <option key={volume}>{volume}</option>
            ))}
          </SelectField>
        </div>
        <TextAreaField id="pf-short" label="Kısa açıklama" rows={2} {...text('shortDescription')} />
        <TextAreaField id="pf-description" label="Açıklama" rows={5} {...text('description')} />
        <TextAreaField
          id="pf-highlights"
          label="Öne çıkan özellikler"
          hint="Her satıra bir özellik yazın (en fazla 10)."
          rows={4}
          {...text('highlights')}
        />
        <CheckboxField id="pf-featured" label="Ana sayfada öne çıkar" checked={values.featured} onChange={(value) => set('featured', value)} />
      </Panel>

      <Panel title="Fiyat ve stok">
        <div className="product-form__grid">
          <FormField id="pf-price" label="Satış fiyatı (₺)" inputMode="decimal" {...text('price')} />
          <FormField
            id="pf-compare"
            label="Eski fiyat (₺)"
            inputMode="decimal"
            hint="İndirim göstermek için güncel fiyattan yüksek bir değer girin."
            {...text('compareAtPrice')}
          />
          {isNew && <FormField id="pf-stock" label="Başlangıç stoğu" inputMode="numeric" {...text('initialStock')} />}
          <FormField
            id="pf-threshold"
            label="Düşük stok eşiği"
            inputMode="numeric"
            hint="Stok bu sayıya inince 'az kaldı' uyarısı çıkar."
            {...text('lowStockThreshold')}
          />
        </div>
      </Panel>

      {formError && (
        <p role="alert" className="product-form__error">
          {formError}
        </p>
      )}
      <div className="product-form__actions">
        <Button type="submit" disabled={isSaving}>
          {isSaving ? 'Kaydediliyor…' : isNew ? 'Ürünü oluştur' : 'Değişiklikleri kaydet'}
        </Button>
      </div>
    </form>
  )
}
