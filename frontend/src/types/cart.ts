/** Sunucunun döndüğü sepet; tutarlar sunucuda hesaplanır. */
export interface ServerCartItem {
  productId: string
  quantity: number
  lineTotal: number
}

export interface ServerCart {
  items: ServerCartItem[]
  itemCount: number
  subtotal: number
}
