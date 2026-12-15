import { trustItems } from '../../config/siteConfig'
import { Container } from '../ui/Container'
import { Icon } from '../ui/Icon'
import './TrustStrip.css'

export const TrustStrip = () => (
  <section className="trust-strip" aria-label="Neden TurkseverOliveOil">
    <Container>
      <ul className="trust-strip__list">
        {trustItems.map((item) => (
          <li key={item.title} className="trust-strip__item">
            <Icon name={item.icon} size={24} />
            <p className="trust-strip__title">{item.title}</p>
            {item.detail && <p className="trust-strip__detail">{item.detail}</p>}
          </li>
        ))}
      </ul>
    </Container>
  </section>
)
