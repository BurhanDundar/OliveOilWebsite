import type { ElementType, ReactNode } from 'react'
import './Container.css'

interface ContainerProps {
  as?: ElementType
  className?: string
  children: ReactNode
}

export const Container = ({ as: Tag = 'div', className = '', children }: ContainerProps) => (
  <Tag className={`container ${className}`.trim()}>{children}</Tag>
)
