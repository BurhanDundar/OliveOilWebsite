import { describe, expect, it } from 'vitest'
import { cartReducer } from './cartReducer'
import { MAX_QUANTITY } from './cartTypes'

describe('cartReducer', () => {
  it('adds a new product', () => {
    expect(cartReducer([], { type: 'add', productId: 'a', quantity: 2 })).toEqual([{ productId: 'a', quantity: 2 }])
  })

  it('accumulates quantity for an existing product', () => {
    const state = [{ productId: 'a', quantity: 2 }]
    expect(cartReducer(state, { type: 'add', productId: 'a', quantity: 3 })).toEqual([{ productId: 'a', quantity: 5 }])
  })

  it('caps quantity at the maximum', () => {
    const state = [{ productId: 'a', quantity: MAX_QUANTITY - 1 }]
    expect(cartReducer(state, { type: 'add', productId: 'a', quantity: 50 })[0].quantity).toBe(MAX_QUANTITY)
  })

  it('never goes below one when setting quantity', () => {
    const state = [{ productId: 'a', quantity: 2 }]
    expect(cartReducer(state, { type: 'setQuantity', productId: 'a', quantity: 0 })[0].quantity).toBe(1)
  })

  it('ignores setQuantity for products not in the cart', () => {
    expect(cartReducer([], { type: 'setQuantity', productId: 'x', quantity: 4 })).toEqual([])
  })

  it('removes a product and leaves the others', () => {
    const state = [
      { productId: 'a', quantity: 1 },
      { productId: 'b', quantity: 1 },
    ]
    expect(cartReducer(state, { type: 'remove', productId: 'a' })).toEqual([{ productId: 'b', quantity: 1 }])
  })

  it('clears the cart', () => {
    expect(cartReducer([{ productId: 'a', quantity: 1 }], { type: 'clear' })).toEqual([])
  })

  it('does not mutate the previous state', () => {
    const state = [{ productId: 'a', quantity: 1 }]
    cartReducer(state, { type: 'add', productId: 'a', quantity: 1 })
    expect(state).toEqual([{ productId: 'a', quantity: 1 }])
  })
})
