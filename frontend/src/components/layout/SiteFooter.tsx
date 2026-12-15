import { footerHelpLinks, footerQuickLinks, siteConfig } from '../../config/siteConfig'
import { Container } from '../ui/Container'
import { BrandLogo } from './BrandLogo'
import { FooterLinkList } from './FooterLinkList'
import { NewsletterForm } from './NewsletterForm'
import './SiteFooter.css'

export const SiteFooter = () => (
  <footer className="site-footer">
    <Container>
      <div className="site-footer__grid">
        <section className="site-footer__intro">
          <BrandLogo inverted />
          <p>{siteConfig.brandSentence}</p>
          <NewsletterForm />
          {siteConfig.socialLinks.length > 0 && (
            <ul className="site-footer__social">
              {siteConfig.socialLinks.map((social) => (
                <li key={social.href}>
                  <a href={social.href} target="_blank" rel="noreferrer">
                    {social.label}
                  </a>
                </li>
              ))}
            </ul>
          )}
        </section>
        <FooterLinkList title="Hızlı Erişim" links={footerQuickLinks} />
        <FooterLinkList title="Yardım" links={footerHelpLinks} />
      </div>
      <p className="site-footer__copyright">{siteConfig.copyright}</p>
    </Container>
  </footer>
)
