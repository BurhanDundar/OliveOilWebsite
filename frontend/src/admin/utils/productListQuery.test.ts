import { describe, expect, it } from 'vitest'
import { readListQuery, writeListQuery } from './productListQuery'

describe('readListQuery', () => {
  it('boş URL varsayılanları verir', () => {
    expect(readListQuery(new URLSearchParams())).toEqual({
      q: '', status: '', category: '', stock: '', sort: 'updated-desc', page: 0,
    })
  })

  it('geçersiz değerleri yok sayar', () => {
    const query = readListQuery(new URLSearchParams('status=HACK&stock=x&category=y&page=-3'))
    expect(query).toMatchObject({ status: '', stock: '', category: '', page: 0 })
  })

  it('geçerli değerleri okur', () => {
    const query = readListQuery(new URLSearchParams('q=zeytin&status=ACTIVE&stock=LOW&page=2'))
    expect(query).toMatchObject({ q: 'zeytin', status: 'ACTIVE', stock: 'LOW', page: 2 })
  })
})

describe('writeListQuery', () => {
  it('varsayılanları yazmaz ve okumayla tutarlıdır', () => {
    const query = { q: ' zeytin ', status: 'DRAFT' as const, category: '' as const, stock: '' as const, sort: 'updated-desc', page: 1 }
    expect(writeListQuery(query).toString()).toBe('q=zeytin&status=DRAFT&page=1')
    expect(readListQuery(writeListQuery(query))).toMatchObject({ q: 'zeytin', status: 'DRAFT', page: 1 })
  })
})
