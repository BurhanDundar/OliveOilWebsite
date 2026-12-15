import { Link } from 'react-router-dom'
import type { NavLink } from '../../config/siteConfig'

interface FooterLinkListProps {
  title: string
  links: NavLink[]
}

export const FooterLinkList = ({ title, links }: FooterLinkListProps) => (
  <nav aria-label={title}>
    <h2 className="site-footer__heading">{title}</h2>
    <ul className="site-footer__links">
      {links.map((link) => (
        <li key={link.to}>
          <Link to={link.to}>{link.label}</Link>
        </li>
      ))}
    </ul>
  </nav>
)
