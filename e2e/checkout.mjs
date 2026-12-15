import { startScenario } from './lib.mjs'

const { browser, page, check, finish, base, consoleProblems } = await startScenario('checkout')
const main = () => page.locator('main').innerText()
const email = `co-${Date.now()}@example.com`

await page.goto(base)
await page.getByRole('button', { name: /Naturel Sızma Zeytinyağı 750 ml sepete ekle/ }).first().click()
await page.getByRole('button', { name: /Naturel Sızma Zeytinyağı 750 ml sepete ekle/ }).first().click()
await page.getByRole('button', { name: /Erken Hasat Zeytinyağı 1 L sepete ekle/ }).first().click()

await page.goto(base + '/cart'); await page.getByText('Erken Hasat').first().waitFor()
await page.getByRole('link', { name: 'Ödeme Yap' }).click()
await page.waitForURL('**/giris')
check('checkout redirects guest to /giris', true)
await page.getByRole('link', { name: 'Kayıt Ol' }).click()
await page.waitForURL('**/kayit')
await page.getByLabel('Ad Soyad').fill('Şerife Test')
await page.getByLabel('E-posta', { exact: true }).fill(email)
await page.getByLabel('Parola').fill('correct-horse-battery')
await page.getByRole('button', { name: 'Kayıt Ol' }).click()
await page.waitForURL('**/checkout')
check('after register returns to /checkout', true)
await page.getByRole('heading', { name: 'Teslimat Bilgileri' }).waitFor()
await page.waitForTimeout(500)
const summary = await page.getByLabel('Sipariş özeti').innerText()
check('summary has 2*749+899 = 2.397', summary.includes('₺2.397'))
check('name prefilled', (await page.getByLabel('Ad Soyad').inputValue()) === 'Şerife Test')

await page.getByRole('button', { name: 'Siparişi Oluştur' }).click()
check('empty form shows validation', (await page.getByText('Geçerli bir telefon numarası girin.').count()) === 1 && (await page.getByText('Adres 10-300').count()) === 1)
check('stayed on checkout', page.url().endsWith('/checkout'))

await page.getByLabel('Telefon').fill('0532 123 45 67')
await page.getByLabel('Şehir').fill('İzmir')
await page.getByLabel('İlçe').fill('Urla')
await page.getByLabel('Adres', { exact: true }).fill('Zeytin Sokak No: 5 Daire: 2')
await page.getByLabel('Posta Kodu').fill('35430')
await page.getByRole('button', { name: 'Siparişi Oluştur' }).click()
await page.waitForURL('**/siparisler/*')
await page.getByRole('heading', { name: 'Siparişiniz alındı' }).waitFor()
let t = await main()
check('confirmation total ₺2.397', t.includes('₺2.397') && t.includes('Ödeme bekleniyor'))
check('address shown', t.includes('Urla / İzmir') && t.includes('Zeytin Sokak'))
check('cart emptied (header count gone)', (await page.getByRole('link', { name: /^Sepet$/ }).count()) === 1)

await page.reload(); await page.getByText('Ödeme bekleniyor').first().waitFor()
check('order reachable after reload', (await main()).includes('₺2.397'))

await page.goto(base + '/checkout'); await page.getByText('Sepetiniz şu an boş').waitFor()
check('checkout with empty cart shows empty state', true)

await page.goto(base + '/hesabim'); await page.getByText('Siparişlerim').waitFor()
await page.getByRole('link', { name: /₺2\.397/ }).waitFor()
check('order listed in account', true)

// other user cannot open the order
const orderUrl = (await page.getByRole('link', { name: /₺2\.397/ }).getAttribute('href'))
await page.getByRole('button', { name: 'Çıkış Yap' }).click(); await page.waitForTimeout(500)
await page.goto(base + '/kayit')
await page.getByLabel('Ad Soyad').fill('Başka Kişi')
await page.getByLabel('E-posta', { exact: true }).fill('other-' + email)
await page.getByLabel('Parola').fill('correct-horse-battery')
await page.getByRole('button', { name: 'Kayıt Ol' }).click(); await page.waitForURL('**/hesabim')
await page.goto(base + orderUrl)
await page.getByText('Sipariş bulunamadı.').waitFor()
check('stranger gets "not found"', true)

await finish()
