import { Link } from 'react-router-dom'
import { siteConfig } from '../../config/siteConfig'
import { Icon } from '../ui/Icon'
import './BrandLogo.css'

export const BrandLogo = ({ inverted = false }: { inverted?: boolean }) => (
  <Link to="/" className={`brand-logo${inverted ? ' brand-logo--inverted' : ''}`} aria-label={`${siteConfig.brandName} ana sayfa`}>
    <Icon name="branch" size={26} />
    <span className="brand-logo__name">{siteConfig.brandName}</span>
  </Link>
)
