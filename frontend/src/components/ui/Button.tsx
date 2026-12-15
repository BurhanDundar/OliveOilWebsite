import type { ButtonHTMLAttributes, ReactNode } from 'react'
import { Link } from 'react-router-dom'
import { Icon, type IconName } from './Icon'
import './Button.css'

type Variant = 'primary' | 'outline' | 'light'

interface BaseProps {
  variant?: Variant
  icon?: IconName
  children: ReactNode
}

const buildClassName = (variant: Variant = 'primary') => `button button--${variant}`

const Content = ({ icon, children }: Pick<BaseProps, 'icon' | 'children'>) => (
  <>
    {children}
    {icon && <Icon name={icon} size={16} />}
  </>
)

export const Button = ({
  variant,
  icon,
  children,
  type = 'button',
  ...rest
}: BaseProps & ButtonHTMLAttributes<HTMLButtonElement>) => (
  <button type={type} className={buildClassName(variant)} {...rest}>
    <Content icon={icon}>{children}</Content>
  </button>
)

export const ButtonLink = ({ variant, icon, children, to }: BaseProps & { to: string }) => (
  <Link to={to} className={buildClassName(variant)}>
    <Content icon={icon}>{children}</Content>
  </Link>
)
