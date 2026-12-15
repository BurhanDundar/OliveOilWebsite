---
description: Build a refined, minimal, natural-light olive oil
  e-commerce storefront that follows the supplied visual reference and
  page-by-page requirements.
name: natural-premium-olive-oil-storefront
---

# Natural Premium Olive Oil E-commerce --- Implementation Skill

## 1. Mission and expected result

Build a complete, responsive, production-quality **olive oil e-commerce
frontend** based on the supplied design reference image:

-   `assets/design-reference.png`

Treat that image as the primary visual direction. Reproduce its overall
composition, visual hierarchy, spacing, palette, typography, imagery
style, and restrained premium atmosphere as closely as practical. Do not
treat it as a loose inspiration board and do not replace it with a
generic e-commerce template.

The brand name shown in the reference is **TurkseverOliveOil**. Use it as the
temporary brand name throughout the implementation unless the project
already contains a confirmed brand name. Keep the brand name easy to
change from one central configuration.

The site should feel: - Natural, calm, authentic, warm, and premium. -
Like a carefully art-directed boutique food brand. - Minimal and easy to
scan, never visually crowded. - Trustworthy and practical as a real
online store. - Editorial in its photography and typography, but
straightforward to shop.

Avoid: - Over-designed layouts, excessive decoration, gradients,
glassmorphism, neon colors, and heavy shadows. - Excessive animation,
parallax, auto-playing video, animated backgrounds, and distracting
motion. - Generic SaaS dashboard styling. - Dense product grids, cramped
spacing, oversized rounded cards, and unnecessary UI elements. -
Artificial-looking stock imagery or overly glossy product renders.

## 2. Required pages

Implement the following pages and make sure navigation between them
works:

1.  Home page (`/`)
2.  Product listing page (`/products`)
3.  Product detail page (`/products/:slug`)
4.  Shopping cart page (`/cart`)
5.  About page (`/about`)

Also implement any small supporting UI required for a usable
storefront: - Header and footer shared across pages. - Responsive mobile
navigation. - Search, account, and cart affordances in the header. If
search/account functionality is not in scope, provide a restrained
working placeholder or clearly defined future integration point rather
than a dead-looking control. - Empty cart state. - Product quantity
controls. - Add-to-cart feedback. - Basic not-found route. - Accessible
focus, hover, disabled, and error states.

Do not invent a complex checkout flow if payment integration is not
specified. The cart's primary action can lead to a clearly marked
checkout placeholder/route prepared for future payment integration.

## 3. Design reference and visual interpretation

The reference image is a collage of five storefront page designs. Follow
its key visual characteristics:

### Global composition

-   Warm off-white / ivory page backgrounds.
-   Olive green as the main action color.
-   Deep earthy green for emphasis.
-   Muted beige and natural stone tones as secondary colors.
-   Large editorial photography, especially olive trees, groves, olives,
    and oil pouring.
-   Delicate borders and restrained separators.
-   Generous whitespace and calm page rhythm.
-   Small, understated icons.
-   Product imagery presented cleanly against natural, neutral
    backgrounds.

### Header

Create a slim, clean, light header: - Brand mark and "TurkseverOliveOil"
wordmark on the left. - Main navigation centered or visually balanced:
Ana Sayfa, Ürünler, Hakkımızda, Blog, İletişim. - Search, account, and
cart icons on the right. - Cart icon may show a small, subtle item
count. - Keep the header consistent on all pages. - On mobile, collapse
navigation into an accessible menu without making the header bulky.

If Blog and İletişim pages are not part of the requested first release,
their links should still be handled intentionally: either route to
simple placeholder pages/sections or omit them consistently. Do not
leave broken links.

### Typography

Use a refined editorial serif for large headlines and a legible modern
sans-serif for body copy, labels, navigation, and controls.

Suggested font pairing: - Headings: `Cormorant Garamond` or
`Playfair Display`. - Body/UI: `DM Sans` or `Inter`.

Use a restrained type scale: - Large hero heading: elegant, readable,
with natural line breaks. - Section headings: serif, moderate size. -
Product names and prices: clean and compact. - Body text: comfortable
line-height and moderate width. - Avoid all-caps-heavy interfaces and
overly bold typography.

Load fonts reliably and provide sensible fallbacks. Do not use too many
font families or weights.

### Color tokens

Use these as the initial design tokens and centralize them in CSS
variables/theme configuration:

  Token               Hex         Usage
  ------------------- ----------- -------------------------------------
  `--color-ivory`     `#F5F1E8`   Main page background
  `--color-olive`     `#777B50`   Primary buttons and accents
  `--color-forest`    `#353D2C`   Deep emphasis, footer, text accents
  `--color-sand`      `#C6AD83`   Subtle secondary accent
  `--color-text`      `#292A24`   Main text
  `--color-muted`     `#77766E`   Secondary text
  `--color-border`    `#E4DED2`   Fine borders and separators
  `--color-surface`   `#FBF9F4`   Cards and elevated surfaces

Keep contrast accessible. The palette should remain soft, but text and
interactive controls must still be readable.

### Spacing, shape, and elevation

-   Use a consistent spacing scale.
-   Prefer generous section padding and clear content groupings.
-   Use subtle corner radii, generally small to medium.
-   Prefer 1px borders over shadows.
-   If shadows are needed, keep them extremely soft and low contrast.
-   Avoid making every section a card.
-   Keep content widths controlled for readability.
-   Use consistent grid gaps and alignments.

### Motion

Animation must be minimal: - Short, subtle hover transitions for links
and buttons. - Small image scale or opacity change only where it
improves feedback. - No scroll-jacking. - No large parallax effects. -
No animated page backgrounds. - Respect `prefers-reduced-motion`. - Keep
transitions generally around 150--250ms and avoid motion that delays
shopping.

## 4. Page-by-page requirements

### 4.1 Home page (`/`)

The home page should immediately communicate the brand, origin, and
product quality.

#### Hero section

-   Large, wide landscape photograph of an olive grove or olive branches
    in natural sunlight.
-   Editorial text positioned over a calm area of the image or in a
    balanced split layout.
-   Headline direction: **"Doğanın En Değerlisi, Sofranızda"**.
-   Supporting line: **"%100 Doğal Zeytinyağı"**.
-   Primary CTA: **"Alışverişe Başla"**, linking to `/products`.
-   Use a restrained olive-green button.
-   Ensure text remains readable over imagery; use careful image
    selection and, only if needed, a very subtle overlay.
-   On mobile, recompose the hero rather than simply shrinking desktop
    text over a busy image.

#### Trust / service strip

Below the hero, add three simple value propositions with small line
icons: - `%100 Doğal` - `Hızlı Teslimat (1–3 İş Günü)` - `Güvenli Ödeme`

Use restrained icons and a quiet background. Do not use large colorful
feature cards.

#### Featured products

-   Section heading: **"Öne Çıkan Ürünler"**.
-   A small "Tüm Ürünler" link to `/products`.
-   Show 3 or 4 product cards depending on viewport width.
-   Each card includes product image, name, size, price, and a small
    add-to-cart action.
-   Keep cards visually light: no heavy shadow, no oversized rounded
    container.
-   Product photos should have consistent aspect ratios and natural
    neutral backgrounds.

#### Editorial image section

-   Wide image showing olive oil being poured, olives, or an olive
    grove.
-   Short message such as **"Sağlıklı bir yaşam için doğal
    zeytinyağı"**.
-   CTA: **"Ürünleri Keşfet"**.
-   This section should feel like a calm editorial interlude, not a
    promotional banner.

#### Footer

-   Brand name and short brand sentence.
-   Newsletter field and subscribe button (if implemented, validate
    input and show feedback).
-   Quick links: Ana Sayfa, Ürünler, Hakkımızda, İletişim.
-   Help links: Sık Sorulan Sorular, Teslimat, İade ve Değişim, Gizlilik
    Politikası.
-   Social links only if real destinations are configured.
-   Small copyright line.

### 4.2 Product listing page (`/products`)

#### Page hero

-   A wide, shallow natural photograph featuring olives or a bowl of
    olives.
-   Page title: **"Ürünler"**.
-   Supporting copy: **"Doğallığıyla öne çıkan zeytinyağlarımızı
    keşfedin."**
-   Keep hero height modest so products remain easy to reach.

#### Listing layout

-   Desktop: filter column on the left and product grid on the right.
-   Tablet/mobile: filters become a compact collapsible panel or drawer.
-   Show result count and a simple sort control above the grid.
-   Sort options can include: Önerilen, Fiyat (Artan), Fiyat (Azalan),
    En Yeniler.

#### Filters

Use understated checkboxes or equivalent controls: - Category: Naturel
Sızma, Organik, Erken Hasat. - Volume: 500 ml, 750 ml, 1 L, 5 L. -
Filters must actually affect the visible products if sample data is
present. - Provide a clear/reset filters action.

#### Product cards

Each card should include: - Product photograph. - Product name. -
Volume. - Price in Turkish lira. - Add-to-cart control. - Optional small
category label, only when useful.

Keep product cards consistent and quiet. Do not add fake ratings, fake
review counts, or promotional badges without real data.

### 4.3 Product detail page (`/products/:slug`)

#### Main product section

-   Desktop: large product photograph on the left, details on the right.
-   Mobile: image first, then product information.
-   Product title example: **"Naturel Sızma Zeytinyağı"**.
-   Volume example: `750 ml`.
-   Example price from the visual direction: `₺749`. Treat this as
    placeholder content, not a real commercial price.
-   A short, natural product description.
-   Key attributes with small check icons:
    -   Soğuk sıkım
    -   Katkısız
    -   Doğal aroma
-   Quantity selector with decrement/increment.
-   Primary action: **"Sepete Ekle"**.
-   Add-to-cart must update shared cart state and provide visible
    confirmation.

#### Information tabs or sections

Use simple tabs or stacked sections: - Ürün Açıklaması - Besin
Değerleri - Teslimat

Do not invent nutritional values, certifications, geographical origin,
harvest date, acidity, or health claims. Use clearly marked placeholder
content until verified product data is supplied.

#### Supporting image

Below product details, add a wide natural image such as olive branches,
an olive grove, or harvest photography.

### 4.4 Shopping cart (`/cart`)

-   Page title: **"Sepetim"**.
-   Short supporting line: **"Sepetinizdeki ürünleri inceleyin."**
-   Use a clear, uncluttered cart table/list.
-   Each line item includes:
    -   Small product thumbnail.
    -   Product name and volume.
    -   Unit price.
    -   Quantity control.
    -   Line total.
    -   Remove action.
-   Display subtotal and total clearly.
-   Primary CTA: **"Ödeme Yap"**.
-   Secondary link: **"Alışverişe Devam Et"**.
-   Cart contents must persist across page navigation. Use the project's
    existing state/persistence approach; if none exists, implement a
    small, well-structured cart store with local persistence.
-   Quantity changes, removal, and totals must work correctly.
-   Provide a thoughtful empty state with a link to `/products`.
-   Do not claim payment is complete unless a real payment provider is
    integrated.

### 4.5 About page (`/about`)

#### Hero

-   Wide, natural olive-grove landscape image.
-   Heading: **"Hakkımızda"**.
-   Supporting line direction: **"Doğanın bize sunduğu en değerli
    mirası, sizlerle buluşturuyoruz."**

#### Story section

-   A large photograph of an olive tree or grove alongside a readable
    text column.
-   Section heading: **"TurkseverOliveOil'nın Hikayesi"**.
-   Explain the brand's values in warm, clear language: care for nature,
    thoughtful production, quality, and respect for the olive harvest.
-   Do not fabricate a founding year, family history, farm location,
    certifications, or production claims. Use neutral editable sample
    copy or explicit placeholders until the owner supplies facts.
-   CTA: **"Daha Fazla"** only if it leads to a meaningful section or
    page.

## 5. Photography and image direction

Photography is one of the most important parts of the design. It should
create the feeling of a real, high-quality olive oil brand.

### Desired imagery

Use images that look like natural editorial food and lifestyle
photography: - Olive groves in warm morning or late-afternoon
sunlight. - Olive branches with leaves and ripe olives. - Glass olive
oil bottles on limestone, linen, or natural stone. - Oil being poured
into a small bowl or onto food. - Harvest scenes and olive trees. -
Warm, soft, directional natural light. - Neutral backgrounds with olive
green, sand, cream, and earthy brown tones.

### Avoid

-   Artificial 3D bottle renders.
-   Overly glossy commercial lighting.
-   Strong saturation and harsh contrast.
-   Busy backgrounds that compete with product labels.
-   Inconsistent image styles across product cards.
-   Images with visible watermarks or unrelated brand labels.
-   Random imagery that does not match the page content.

### Image implementation rules

-   Use real, licensed, project-owned, or otherwise permitted images.
-   Do not hotlink unstable image URLs.
-   Keep image dimensions and aspect ratios consistent within each
    component.
-   Use `object-fit: cover` for editorial imagery and `contain` where
    the full product bottle must remain visible.
-   Provide meaningful alt text.
-   Optimize image size and use responsive image loading where
    supported.
-   If final brand photography is unavailable, use clearly replaceable
    placeholders with a consistent visual style. Do not pretend
    placeholder images are actual product photography.

## 6. Component architecture

Build reusable components rather than duplicating page markup. Suggested
structure (adapt to the repository's existing conventions):

``` text
src/
  components/
    layout/
      SiteHeader
      SiteFooter
      MainLayout
      MobileNavigation
    home/
      HeroSection
      TrustStrip
      FeaturedProducts
      EditorialBanner
    products/
      ProductCard
      ProductGrid
      ProductFilters
      ProductSort
      ProductGallery
      ProductInfo
      QuantitySelector
    cart/
      CartItem
      CartSummary
      EmptyCart
    ui/
      Button
      Icon
      SectionHeading
      Container
  pages/ or app/
    HomePage
    ProductsPage
    ProductDetailPage
    CartPage
    AboutPage
  data/
    products
    siteConfig
  state/ or store/
    cartStore
  styles/
    tokens
    globals
```

Architecture requirements: - Follow the framework and conventions
already present in the repository. - Reuse existing dependencies where
sensible; do not install libraries unnecessarily. - Keep components
focused and readable. - Keep product data separate from presentation. -
Centralize brand text, navigation, and design tokens. - Use semantic
HTML. - Ensure buttons are buttons, links are links, and form controls
have labels. - Add accessible names to icon-only controls. - Keep cart
state and price calculations out of purely presentational components. -
Avoid giant single-file components.

## 7. Responsive behavior

The site must work well on desktop, tablet, and mobile.

### Desktop

-   Preserve the spacious editorial layout from the reference.
-   Use a centered content container with a sensible maximum width.
-   Keep the product listing filters and grid balanced.
-   Do not stretch text lines excessively.

### Tablet

-   Reduce grid columns gracefully.
-   Keep hero text and imagery balanced.
-   Make filter controls easy to access.

### Mobile

-   Use a compact header and accessible navigation.
-   Stack hero content in a deliberate order.
-   Use a 2-column product grid only when cards remain comfortably
    readable; otherwise use one column.
-   Convert cart rows into clear stacked item layouts.
-   Make quantity controls and CTAs touch-friendly.
-   Prevent horizontal overflow.
-   Keep body text comfortably readable.
-   Do not simply scale down the desktop layout.

## 8. Functional requirements

At minimum, implement and verify: - Navigation between all required
pages. - Product listing from a central product data source. - Product
detail route based on product slug/id. - Add-to-cart from product cards
and product detail. - Cart quantity increment/decrement. - Remove item
from cart. - Correct subtotal and total calculations. - Cart persistence
across refreshes, if local persistence is used. - Filters and sorting on
the product listing page. - Empty cart state. - Responsive mobile
navigation. - Clear feedback after add-to-cart and other important
actions. - Working links and no dead buttons.

Use sample product data only as clearly editable demo content. Prices
and product details must be easy to replace. Do not invent real
certifications, nutritional information, awards, customer testimonials,
or health benefits.

## 9. Quality, accessibility, and performance

-   Use semantic landmarks: `header`, `nav`, `main`, `section`,
    `footer`.
-   Maintain keyboard accessibility.
-   Provide visible focus indicators.
-   Ensure sufficient color contrast.
-   Respect reduced-motion preferences.
-   Use descriptive image alt text.
-   Avoid layout shifts by reserving image dimensions/aspect ratios.
-   Lazy-load below-the-fold images where appropriate.
-   Keep dependencies lean.
-   Avoid console errors and React warnings.
-   Avoid duplicated keys and unstable list rendering.
-   Handle missing product data and invalid routes gracefully.
-   Ensure the site does not overflow horizontally at common viewport
    sizes.

## 10. Implementation workflow --- follow in order

1.  Inspect the existing repository before changing files.
2.  Identify framework, package manager, routes, styling system, and
    existing reusable components.
3.  Preserve working project conventions and avoid unnecessary rewrites.
4.  Review `assets/design-reference.png` and map each visible page to
    the requirements in this skill.
5.  Establish design tokens, typography, global layout, and shared
    header/footer first.
6.  Implement the home page and shared components.
7.  Implement product listing and product detail pages.
8.  Implement cart state and cart page.
9.  Implement the about page.
10. Implement responsive behavior and accessibility.
11. Run the available lint, type-check, and build commands.
12. Fix errors rather than merely reporting them.
13. Test key flows: browse products → open detail → add to cart → update
    quantity → remove item → refresh → verify persistence.
14. Summarize what was implemented, list any assumptions/placeholders,
    and state the commands used to verify the project.

Do not stop after creating a static mockup. The result must be a
functioning frontend with working navigation and cart interactions.

## 11. Final acceptance checklist

The work is complete only when:

-   [ ] All five required pages exist and are navigable.
-   [ ] The visual result clearly follows the supplied reference image.
-   [ ] The palette, typography, spacing, and photography feel natural
    and premium.
-   [ ] The interface is calm, minimal, and not visually tiring.
-   [ ] Animations are subtle and limited.
-   [ ] Shared header and footer are consistent.
-   [ ] Product cards and product detail pages use consistent data.
-   [ ] Add-to-cart works from all relevant entry points.
-   [ ] Cart quantity, removal, and totals work correctly.
-   [ ] Cart persists across navigation and refresh when persistence is
    configured.
-   [ ] Filters and sorting work with the sample data.
-   [ ] Mobile and tablet layouts are intentionally designed.
-   [ ] Keyboard focus and accessible labels are present.
-   [ ] No fake factual claims, certifications, reviews, or nutritional
    data are presented as real.
-   [ ] Lint/type-check/build commands pass, or any pre-existing
    blockers are explicitly documented.

## 12. Important instruction to the coding agent

Prioritize fidelity to the supplied reference over adding extra
features. If a design decision is unclear, choose the simpler, quieter,
more natural option. Do not add visual effects or components just
because they are fashionable. The final website should feel like a
premium olive oil brand with a calm Mediterranean identity --- not a
generic online shop.
