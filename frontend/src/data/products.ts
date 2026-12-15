import type { CategoryId, Product, SortOption, Volume } from '../types/product'

/*
 * DEMO İÇERİK: Fiyatlar, açıklamalar ve görseller yer tutucudur.
 * Doğrulanmış ürün verisi geldiğinde yalnızca bu dosya güncellenmelidir.
 */

export const categories: { id: CategoryId; label: string }[] = [
  { id: 'naturel-sizma', label: 'Naturel Sızma' },
  { id: 'organik', label: 'Organik' },
  { id: 'erken-hasat', label: 'Erken Hasat' },
]

export const volumes: Volume[] = ['500 ml', '750 ml', '1 L', '5 L']

export const sortOptions: { value: SortOption; label: string }[] = [
  { value: 'recommended', label: 'Önerilen' },
  { value: 'price-asc', label: 'Fiyat (Artan)' },
  { value: 'price-desc', label: 'Fiyat (Azalan)' },
  { value: 'newest', label: 'En Yeniler' },
]

const highlights = ['Soğuk sıkım', 'Katkısız', 'Doğal aroma']
const description = 'Zeytinlerin özenle işlenmesiyle elde edilen, doğal aromasını koruyan zeytinyağı. (Örnek açıklama)'

export const products: Product[] = [
  {
    id: 'sizma-750',
    slug: 'naturel-sizma-zeytinyagi-750ml',
    name: 'Naturel Sızma Zeytinyağı',
    category: 'naturel-sizma',
    volume: '750 ml',
    price: 749,
    image: '/images/product-sizma.svg',
    imageAlt: 'Naturel sızma zeytinyağı şişesi (yer tutucu görsel)',
    shortDescription: description,
    highlights,
    featured: true,
    addedAt: '2026-03-01',
  },
  {
    id: 'erken-1l',
    slug: 'erken-hasat-zeytinyagi-1l',
    name: 'Erken Hasat Zeytinyağı',
    category: 'erken-hasat',
    volume: '1 L',
    price: 899,
    image: '/images/product-erken.svg',
    imageAlt: 'Erken hasat zeytinyağı şişesi (yer tutucu görsel)',
    shortDescription: description,
    highlights,
    featured: true,
    addedAt: '2026-04-10',
  },
  {
    id: 'organik-750',
    slug: 'organik-zeytinyagi-750ml',
    name: 'Organik Zeytinyağı',
    category: 'organik',
    volume: '750 ml',
    price: 799,
    image: '/images/product-organik.svg',
    imageAlt: 'Organik zeytinyağı şişesi (yer tutucu görsel)',
    shortDescription: description,
    highlights,
    featured: true,
    addedAt: '2026-02-15',
  },
  {
    id: 'sizma-1l',
    slug: 'naturel-sizma-zeytinyagi-1l',
    name: 'Naturel Sızma Zeytinyağı',
    category: 'naturel-sizma',
    volume: '1 L',
    price: 849,
    image: '/images/product-sizma.svg',
    imageAlt: 'Naturel sızma zeytinyağı şişesi (yer tutucu görsel)',
    shortDescription: description,
    highlights,
    featured: true,
    addedAt: '2026-01-20',
  },
  {
    id: 'erken-5l',
    slug: 'erken-hasat-zeytinyagi-5l',
    name: 'Erken Hasat Zeytinyağı',
    category: 'erken-hasat',
    volume: '5 L',
    price: 3499,
    image: '/images/product-erken.svg',
    imageAlt: 'Erken hasat zeytinyağı teneke/şişe (yer tutucu görsel)',
    shortDescription: description,
    highlights,
    featured: false,
    addedAt: '2026-05-05',
  },
  {
    id: 'organik-5l',
    slug: 'organik-zeytinyagi-5l',
    name: 'Organik Zeytinyağı',
    category: 'organik',
    volume: '5 L',
    price: 3299,
    image: '/images/product-organik.svg',
    imageAlt: 'Organik zeytinyağı büyük boy ambalaj (yer tutucu görsel)',
    shortDescription: description,
    highlights,
    featured: false,
    addedAt: '2026-05-20',
  },
]

export const getProductById = (id: string) => products.find((product) => product.id === id)
export const getProductBySlug = (slug: string) => products.find((product) => product.slug === slug)
export const getFeaturedProducts = () => products.filter((product) => product.featured)
export const getCategoryLabel = (id: CategoryId) => categories.find((category) => category.id === id)?.label ?? id
