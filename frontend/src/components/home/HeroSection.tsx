import { ButtonLink } from '../ui/Button'
import { Container } from '../ui/Container'
import './HeroSection.css'

export const HeroSection = () => (
  <section className="hero-section">
    <img
      className="hero-section__image"
      src="/images/hero-grove.svg"
      alt="Gün batımında zeytin bahçesi ve uzaktaki tepeler (yer tutucu görsel)"
      width={1600}
      height={800}
    />
    <Container className="hero-section__container">
      <div className="hero-section__content">
        <h1 className="hero-section__title">
          Doğanın
          <br />
          En Değerlisi,
          <br />
          Sofranızda
        </h1>
        <p className="hero-section__subtitle">%100 Doğal Zeytinyağı</p>
        <ButtonLink to="/products" icon="arrow">
          Alışverişe Başla
        </ButtonLink>
      </div>
    </Container>
  </section>
)
