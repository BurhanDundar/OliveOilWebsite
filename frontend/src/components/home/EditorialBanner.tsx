import { ButtonLink } from '../ui/Button'
import { Container } from '../ui/Container'
import './EditorialBanner.css'

export const EditorialBanner = () => (
  <section className="editorial-banner">
    <img
      className="editorial-banner__image"
      src="/images/oil-pour.svg"
      alt="Cam kaseye zeytinyağı dökülüyor (yer tutucu görsel)"
      loading="lazy"
    />
    <Container className="editorial-banner__container">
      <div className="editorial-banner__content">
        <h2 className="editorial-banner__title">
          Sağlıklı bir yaşam için
          <br />
          doğal zeytinyağı
        </h2>
        <ButtonLink to="/products" variant="light" icon="arrow">
          Ürünleri Keşfet
        </ButtonLink>
      </div>
    </Container>
  </section>
)
