import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useCart } from '../../state/useCart'
import { Icon } from '../ui/Icon'
import './HeaderActions.css'

/** Arama, hesap ve sepet kısayolları. */
export const HeaderActions = () => {
  const { itemCount } = useCart()
  const navigate = useNavigate()
  const [isSearchOpen, setIsSearchOpen] = useState(false)
  const [query, setQuery] = useState('')

  const submitSearch = (event: FormEvent) => {
    event.preventDefault()
    const trimmed = query.trim()
    navigate(trimmed ? `/products?q=${encodeURIComponent(trimmed)}` : '/products')
    setIsSearchOpen(false)
  }

  return (
    <div className="header-actions">
      {isSearchOpen && (
        <form className="header-actions__search" role="search" onSubmit={submitSearch}>
          <label className="visually-hidden" htmlFor="header-search">
            Ürün ara
          </label>
          <input
            id="header-search"
            type="search"
            value={query}
            onChange={(event) => setQuery(event.target.value)}
            placeholder="Ürün ara"
            autoFocus
          />
        </form>
      )}
      <button
        type="button"
        className="header-actions__item"
        aria-label={isSearchOpen ? 'Aramayı kapat' : 'Ara'}
        aria-expanded={isSearchOpen}
        onClick={() => setIsSearchOpen((open) => !open)}
      >
        <Icon name={isSearchOpen ? 'close' : 'search'} />
      </button>
      <Link to="/hesabim" className="header-actions__item" aria-label="Hesabım">
        <Icon name="user" />
      </Link>
      <Link
        to="/cart"
        className="header-actions__item"
        aria-label={itemCount > 0 ? `Sepet, ${itemCount} ürün` : 'Sepet'}
      >
        <Icon name="cart" />
        {itemCount > 0 && <span className="header-actions__count">{itemCount}</span>}
      </Link>
    </div>
  )
}
