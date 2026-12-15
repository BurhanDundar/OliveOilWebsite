export interface ShippingAddress {
  fullName: string
  phone: string
  city: string
  district: string
  addressLine: string
  /** Boş olabilir. */
  postalCode: string
}

export interface OrderItem {
  productId: string
  productName: string
  unitPrice: number
  quantity: number
  lineTotal: number
}

export interface Order {
  id: string
  status: 'PENDING_PAYMENT'
  total: number
  shippingAddress: ShippingAddress
  items: OrderItem[]
  createdAt: string
}
