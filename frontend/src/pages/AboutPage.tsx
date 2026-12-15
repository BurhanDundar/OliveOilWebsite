import { StorySection } from '../components/about/StorySection'
import { PageHero } from '../components/ui/PageHero'

export const AboutPage = () => (
  <>
    <PageHero
      title="Hakkımızda"
      description="Doğanın bize sunduğu en değerli mirası, sizlerle buluşturuyoruz."
      image="/images/about-hero.svg"
      imageAlt="Zeytin ağaçları ve tepeler (yer tutucu görsel)"
    />
    <StorySection />
  </>
)
