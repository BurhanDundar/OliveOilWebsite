/** Sunucunun döndüğü sepet; tutarlar sunucuda hesaplanır. */
export interface ServerCartItem {
  productId: string
  quantity: number
  lineTotal: number
  /** Şu an alınabilecek en fazla adet (stok). */
  availableQuantity: number
  /** false ise ürün tükenmiş/satıştan kalkmış ya da adet stoğu aşıyor; sipariş verilemez. */
  available: boolean
}

export interface ServerCart {
  items: ServerCartItem[]
  itemCount: number
  subtotal: number
}
