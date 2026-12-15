import { Link } from 'react-router-dom'
import { Icon } from './Icon'
import './SectionHeading.css'

interface SectionHeadingProps {
  title: string
  action?: { label: string; to: string }
}

export const SectionHeading = ({ title, action }: SectionHeadingProps) => (
  <div className="section-heading">
    <h2 className="section-heading__title">{title}</h2>
    {action && (
      <Link to={action.to} className="section-heading__action">
        {action.label}
        <Icon name="arrow" size={14} />
      </Link>
    )}
  </div>
)
