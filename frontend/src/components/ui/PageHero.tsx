import { Container } from './Container'
import './PageHero.css'

interface PageHeroProps {
  title: string
  description: string
  image: string
  imageAlt: string
}

/** Ürünler, Sepet ve Hakkımızda sayfalarının ortak, alçak görsel başlığı. */
export const PageHero = ({ title, description, image, imageAlt }: PageHeroProps) => (
  <section className="page-hero">
    <img className="page-hero__image" src={image} alt={imageAlt} />
    <Container className="page-hero__content">
      <h1 className="page-hero__title">{title}</h1>
      <p className="page-hero__description">{description}</p>
    </Container>
  </section>
)
