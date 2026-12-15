import type { ReactNode } from 'react'
import './Panel.css'

interface PanelProps {
  title?: string
  children: ReactNode
  className?: string
}

export const Panel = ({ title, children, className = '' }: PanelProps) => (
  <section className={`admin-panel ${className}`.trim()}>
    {title && <h2>{title}</h2>}
    {children}
  </section>
)
