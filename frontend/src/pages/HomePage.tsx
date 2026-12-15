import { EditorialBanner } from '../components/home/EditorialBanner'
import { FeaturedProducts } from '../components/home/FeaturedProducts'
import { HeroSection } from '../components/home/HeroSection'
import { TrustStrip } from '../components/home/TrustStrip'

export const HomePage = () => (
  <>
    <HeroSection />
    <TrustStrip />
    <FeaturedProducts />
    <EditorialBanner />
  </>
)
