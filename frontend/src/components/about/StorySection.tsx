import { aboutContent } from '../../data/aboutContent'
import { ButtonLink } from '../ui/Button'
import { Container } from '../ui/Container'
import './StorySection.css'

export const StorySection = () => (
  <section className="story-section">
    <Container className="story-section__layout">
      <img
        className="story-section__image"
        src="/images/olive-tree.svg"
        alt="Yaşlı bir zeytin ağacı (yer tutucu görsel)"
        loading="lazy"
        width={800}
        height={900}
      />
      <div className="story-section__text">
        <h2>{aboutContent.title}</h2>
        {aboutContent.paragraphs.map((paragraph) => (
          <p key={paragraph}>{paragraph}</p>
        ))}
        <p className="story-section__note">{aboutContent.note}</p>
        <ButtonLink to="/products" icon="arrow">
          Ürünlerimizi Keşfedin
        </ButtonLink>
      </div>
    </Container>
  </section>
)
