import './Badge.css'

export type BadgeTone = 'neutral' | 'success' | 'warning' | 'danger' | 'info'

export const Badge = ({ tone = 'neutral', children }: { tone?: BadgeTone; children: string }) => (
  <span className={`admin-badge admin-badge--${tone}`}>{children}</span>
)
