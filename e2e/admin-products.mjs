import { mkdtempSync, writeFileSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { deflateSync } from 'node:zlib'
import { startScenario } from './lib.mjs'

/*
 * Yönetim paneli: erişim denetimi, ürün oluşturma → görsel → yayınlama → stok → arşivleme.
 * Gerekli ortam değişkenleri: E2E_ADMIN_EMAIL, E2E_ADMIN_PASSWORD (yerel yönetici hesabı).
 */
const adminEmail = process.env.E2E_ADMIN_EMAIL
const adminPassword = process.env.E2E_ADMIN_PASSWORD
if (!adminEmail || !adminPassword) {
  console.error('E2E_ADMIN_EMAIL ve E2E_ADMIN_PASSWORD gerekli.')
  process.exit(2)
}

const { browser, page, check, finish, base } = await startScenario('admin-products')
const main = () => page.locator('main').innerText()
const productName = `E2E Ürün ${Date.now()}`

// 1x1 PNG (bağımlılıksız üretilir)
const crc32 = (buffer) => {
  let crc = ~0
  for (const byte of buffer) {
    crc ^= byte
    for (let bit = 0; bit < 8; bit++) crc = crc & 1 ? (crc >>> 1) ^ 0xedb88320 : crc >>> 1
  }
  return ~crc >>> 0
}
const chunk = (type, data) => {
  const body = Buffer.concat([Buffer.from(type), data])
  const length = Buffer.alloc(4); length.writeUInt32BE(data.length)
  const crc = Buffer.alloc(4); crc.writeUInt32BE(crc32(body))
  return Buffer.concat([length, body, crc])
}
const ihdr = Buffer.alloc(13); ihdr.writeUInt32BE(1, 0); ihdr.writeUInt32BE(1, 4); ihdr[8] = 8; ihdr[9] = 2
const png = Buffer.concat([
  Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]),
  chunk('IHDR', ihdr), chunk('IDAT', deflateSync(Buffer.from([0, 94, 98, 61]))), chunk('IEND', Buffer.alloc(0)),
])
const imagePath = join(mkdtempSync(join(tmpdir(), 'e2e-img-')), 'urun.png')
writeFileSync(imagePath, png)

const login = async (email, password) => {
  await page.goto(`${base}/giris`)
  await page.getByLabel('E-posta', { exact: true }).fill(email)
  await page.getByLabel('Parola').fill(password)
  await page.getByRole('button', { name: 'Giriş Yap' }).click()
  await page.waitForURL('**/hesabim')
}

// --- erişim denetimi ---
await page.goto(`${base}/admin`)
await page.waitForURL('**/giris')
check('anonymous /admin redirects to login', true)

const userEmail = `e2e-user-${Date.now()}@example.com`
await page.goto(`${base}/kayit`)
await page.getByLabel('Ad Soyad').fill('E2E Müşteri')
await page.getByLabel('E-posta', { exact: true }).fill(userEmail)
await page.getByLabel('Parola').fill('correct-horse-battery')
await page.getByRole('button', { name: 'Kayıt Ol' }).click()
await page.waitForURL('**/hesabim')
check('customer sees no admin link', (await page.getByRole('link', { name: 'Yönetim Paneli' }).count()) === 0)
await page.goto(`${base}/admin`)
await page.getByRole('heading', { name: 'Erişim yok' }).waitFor()
check('customer gets "Erişim yok" on /admin', true)
await page.goto(`${base}/hesabim`)
await page.getByRole('button', { name: 'Çıkış Yap' }).click()

// --- yönetici girişi ve genel bakış ---
await login(adminEmail, adminPassword)
await page.getByRole('link', { name: 'Yönetim Paneli' }).click()
await page.waitForURL('**/admin')
await page.getByRole('heading', { name: 'Genel Bakış' }).waitFor()
await page.getByText('Sipariş durumları').waitFor()
check('dashboard shows KPI cards and status summary', (await main()).includes('Ortalama sepet') && (await main()).includes('Ödeme bekleniyor'))

// --- ürün listesi: arama + filtre URL'de ---
await page.getByRole('link', { name: 'Ürünler' }).click()
await page.waitForURL('**/admin/urunler')
await page.getByLabel('Ara').fill('erken')
await page.waitForURL('**q=erken**')
await page.waitForFunction(() => document.querySelectorAll('tbody tr').length > 0)
check('search narrows the list and is kept in URL', (await page.locator('tbody tr').count()) >= 1 && page.url().includes('q=erken'))
await page.getByLabel('Ara').fill('')
await page.getByLabel('Durum').selectOption('DRAFT')
await page.waitForURL('**status=DRAFT**')
check('status filter in URL', true)

// --- yeni ürün ---
await page.getByRole('link', { name: 'Yeni ürün' }).click()
await page.waitForURL('**/admin/urunler/yeni')
await page.getByRole('button', { name: 'Ürünü oluştur' }).click()
check('client validation on empty form', (await page.getByText('Ürün adı zorunludur.').count()) === 1 && (await page.getByText('Geçerli bir fiyat girin').count()) === 1)
await page.getByLabel('Ürün adı').fill(productName)
await page.getByLabel('Kısa açıklama').fill('E2E kısa açıklama')
await page.getByLabel('Satış fiyatı (₺)').fill('100,50')
await page.getByLabel('Eski fiyat (₺)').fill('90')
await page.getByRole('button', { name: 'Ürünü oluştur' }).click()
check('old price must exceed price', (await page.getByText('Eski fiyat, güncel fiyattan yüksek olmalıdır.').count()) === 1)
await page.getByLabel('Eski fiyat (₺)').fill('150')
await page.getByLabel('Başlangıç stoğu').fill('3')
await page.getByRole('button', { name: 'Ürünü oluştur' }).click()
await page.waitForURL(/\/admin\/urunler\/[0-9a-f-]{36}$/)
await page.getByRole('heading', { name: productName }).waitFor()
check('created as draft', (await main()).includes('Şu an: Taslak'))
check('stock shows 3', (await page.locator('.product-stock__current').innerText()).includes('3'))

// --- yayınlamak için görsel gerekir ---
await page.getByRole('button', { name: 'Yayınla' }).click()
await page.getByText(/görsel/i).first().waitFor()
check('publishing without image is refused', (await main()).includes('Şu an: Taslak'))

await page.locator('#product-image-input').setInputFiles(imagePath)
await page.getByText('Ana görsel', { exact: true }).waitFor()
check('image uploaded and marked as main', (await page.locator('.product-images__list img').count()) === 1)
const imageSrc = await page.locator('.product-images__list img').getAttribute('src')
const imageResponse = await page.request.get(imageSrc)
check('uploaded image is publicly readable', imageResponse.status() === 200)

await page.locator('#product-image-input').setInputFiles(imagePath)
await page.waitForFunction(() => document.querySelectorAll('.product-images__list img').length === 2)
check('second image uploaded', true)

await page.getByRole('button', { name: 'Yayınla' }).click()
await page.getByText('Şu an: Yayında').waitFor()
check('product published', true)

// --- stok düzeltme ---
await page.getByLabel('Değişim').fill('abc')
await page.getByRole('button', { name: 'Stoğu güncelle' }).click()
check('stock delta validated', (await page.getByText('Sıfırdan farklı bir tam sayı').count()) === 1)
await page.getByLabel('Değişim').fill('5')
await page.getByLabel('Not (isteğe bağlı)').fill('E2E mal girişi')
await page.getByRole('button', { name: 'Stoğu güncelle' }).click()
await page.waitForFunction(() => document.querySelector('.product-stock__current')?.textContent?.includes('8'))
check('stock is 8 after +5', true)
await page.getByText('E2E mal girişi').waitFor()
check('stock history lists the adjustment', true)
await page.getByLabel('Değişim').fill('-100')
await page.getByRole('button', { name: 'Stoğu güncelle' }).click()
await page.getByText(/Stok negatif olamaz/).waitFor()
check('stock cannot go negative', true)

// --- mağazada görünür ---
const storefront = await browser.newPage()
await storefront.goto(`${base}/products`)
await storefront.getByText(productName).first().waitFor()
check('published product (with image) is visible in the storefront', true)

// --- galeri: iki görsel → küçük resim şeridi, tıklayınca ana görsel değişir ---
const detailPath = await page.getByRole('link', { name: 'Mağazada gör' }).getAttribute('href')
await storefront.goto(`${base}${detailPath}`)
await storefront.getByRole('list', { name: 'Ürün görselleri' }).waitFor()
check('detail page shows a thumbnail strip for 2 images', (await storefront.locator('.product-gallery__thumbs button').count()) === 2)
const secondThumb = storefront.getByRole('button', { name: 'Görsel 2 / 2' })
await secondThumb.click()
check('clicking a thumbnail selects it', (await secondThumb.getAttribute('aria-pressed')) === 'true')
const secondSrc = await secondThumb.locator('img').getAttribute('src')
check('main image switches to the selected one', (await storefront.locator('.product-gallery__main').getAttribute('src')) === secondSrc)
await storefront.close()

// --- arşivle ---
page.once('dialog', (dialog) => dialog.accept())
await page.getByRole('button', { name: 'Arşivle' }).click()
await page.getByText('Şu an: Arşiv').waitFor()
check('product archived', true)
const storefront2 = await browser.newPage()
await storefront2.goto(`${base}/products`)
await storefront2.waitForTimeout(800)
check('archived product disappears from the storefront', (await storefront2.getByText(productName).count()) === 0)
await storefront2.close()

await finish()
