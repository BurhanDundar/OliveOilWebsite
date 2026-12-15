import { NavLink } from 'react-router-dom'
import { mainNavigation } from '../../config/siteConfig'
import './MainNavigation.css'

interface MainNavigationProps {
  onNavigate?: () => void
  orientation?: 'horizontal' | 'vertical'
}

export const MainNavigation = ({ onNavigate, orientation = 'horizontal' }: MainNavigationProps) => (
  <nav aria-label="Ana menü">
    <ul className={`main-navigation main-navigation--${orientation}`}>
      {mainNavigation.map((link) => (
        <li key={link.to}>
          <NavLink to={link.to} end={link.to === '/'} className="main-navigation__link" onClick={onNavigate}>
            {link.label}
          </NavLink>
        </li>
      ))}
    </ul>
  </nav>
)
