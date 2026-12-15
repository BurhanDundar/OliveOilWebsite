import { ButtonLink } from '../components/ui/Button'
import { Container } from '../components/ui/Container'
import './PlaceholderPage.css'

interface PlaceholderPageProps {
  title: string
  description: string
}

/** İçeriği henüz hazır olmayan sayfalar (Blog, İletişim, Ödeme vb.) için. */
export const PlaceholderPage = ({ title, description }: PlaceholderPageProps) => (
  <Container className="placeholder-page">
    <h1>{title}</h1>
    <p>{description}</p>
    <ButtonLink to="/" variant="outline">
      Ana Sayfaya Dön
    </ButtonLink>
  </Container>
)
