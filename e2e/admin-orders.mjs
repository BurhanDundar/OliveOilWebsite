import { startScenario } from './lib.mjs'

/*
 * Sipariş yönetimi: müşteri sipariş verir → yönetici arar, durumu ilerletir (takip no), iptal eder (stok iadesi);
 * müşteri güncel durumu görür ve kendi ödenmemiş siparişini iptal eder; kullanıcı yönetimi ve denetim kaydı.
 * Ayrıca mağazada indirimli fiyat gösterimini doğrular. E2E_ADMIN_EMAIL / E2E_ADMIN_PASSWORD gerekir.
 */
const adminEmail = process.env.E2E_ADMIN_EMAIL
const adminPassword = process.env.E2E_ADMIN_PASSWORD
if (!adminEmail || !adminPassword) {
  console.error('E2E_ADMIN_EMAIL ve E2E_ADMIN_PASSWORD gerekli.')
  process.exit(2)
}

const { browser, page, check, finish, base } = await startScenario('admin-orders')
const main = () => page.locator('main').innerText()
const customerEmail = `e2e-order-${Date.now()}@example.com`
const PASSWORD = 'correct-horse-battery'

const login = async (email, password) => {
  await page.goto(`${base}/giris`)
  await page.getByLabel('E-posta', { exact: true }).fill(email)
  await page.getByLabel('Parola').fill(password)
  await page.getByRole('button', { name: 'Giriş Yap' }).click()
  await page.waitForURL('**/hesabim')
}
const logout = async () => {
  await page.goto(`${base}/hesabim`)
  await page.getByRole('button', { name: 'Çıkış Yap' }).click()
  await page.waitForURL('**/giris')
}
const placeOrder = async (outcome) => {
  await page.goto(`${base}/products`)
  await page.getByRole('button', { name: /Naturel Sızma Zeytinyağı 750 ml sepete ekle/ }).first().click()
  await page.getByRole('link', { name: /Sepet, 1 ürün/ }).waitFor()
  await page.goto(`${base}/checkout`)
  await page.getByRole('heading', { name: 'Teslimat Bilgileri' }).waitFor()
  await page.getByLabel('Telefon').fill('0532 123 45 67')
  await page.getByLabel('Şehir').fill('İzmir')
  await page.getByLabel('İlçe').fill('Urla')
  await page.getByLabel('Adres', { exact: true }).fill('Zeytin Sokak No: 5 Daire: 2')
  await page.getByLabel('Posta Kodu').fill('35430')
  await page.getByRole('button', { name: 'Siparişi Oluştur' }).click()
  await page.waitForURL('**/odeme/test?token=*')
  await page.getByRole('button', { name: outcome ? 'Ödemeyi başarılı say' : 'Ödemeyi başarısız say' }).click()
  await page.waitForURL('**/siparisler/*')
  await page.getByRole('heading', { name: 'Sipariş Detayı' }).waitFor()
  return new URL(page.url()).pathname.split('/').pop()
}

// --- mağazada indirim gösterimi ---
await page.goto(`${base}/products`)
await page.getByText('Erken Hasat Zeytinyağı').first().waitFor()
check('discounted product shows old price and percent', (await main()).includes('indirim') && (await page.locator('.price-tag__old').count()) >= 1)

// --- müşteri kayıt + iki sipariş ---
await page.goto(`${base}/kayit`)
await page.getByLabel('Ad Soyad').fill('E2E Sipariş Müşterisi')
await page.getByLabel('E-posta', { exact: true }).fill(customerEmail)
await page.getByLabel('Parola').fill(PASSWORD)
await page.getByRole('button', { name: 'Kayıt Ol' }).click()
await page.waitForURL('**/hesabim')
const firstOrderId = await placeOrder(true)
await page.getByText('Ödeme alındı').first().waitFor()
check('successful payment marks the order paid', (await page.getByRole('button', { name: 'Hemen Öde' }).count()) === 0)
const secondOrderId = await placeOrder(false)
check('customer placed two orders', firstOrderId !== secondOrderId)
check('failed payment keeps the order unpaid with a retry button', (await page.getByRole('button', { name: 'Hemen Öde' }).count()) === 1)

// --- müşteri ikinci siparişi kendisi iptal eder ---
page.once('dialog', (dialog) => dialog.accept())
await page.getByRole('button', { name: 'Siparişi İptal Et' }).click()
await page.getByText('İptal edildi').first().waitFor()
check('customer cancelled own pending order', (await page.getByRole('button', { name: 'Siparişi İptal Et' }).count()) === 0)
await logout()

// --- yönetici: arama ve durum akışı ---
await login(adminEmail, adminPassword)
await page.goto(`${base}/admin/siparisler`)
await page.getByLabel('Ara').fill(customerEmail)
await page.waitForFunction(() => document.querySelectorAll('tbody tr').length === 2)
check('search by customer e-mail finds both orders', true)
await page.getByLabel('Durum').selectOption('PAID')
await page.waitForFunction(() => document.querySelectorAll('tbody tr').length === 1)
check('status filter narrows to the paid order', page.url().includes('status=PAID'))

await page.locator('tbody a').first().click()
await page.waitForURL(`**/admin/siparisler/${firstOrderId}`)
await page.getByRole('heading', { name: /Sipariş #/ }).waitFor()
check('detail shows customer e-mail', (await main()).includes(customerEmail))

const setStatus = async (label, extra) => {
  await page.getByLabel('Yeni durum').selectOption({ label })
  if (extra) await extra()
  await page.getByRole('button', { name: 'Durumu güncelle' }).click()
}
check('admin cannot set "Ödeme alındı" manually', (await page.locator('#order-next-status option', { hasText: 'Ödeme alındı' }).count()) === 0)
check('admin payments panel lists the successful payment', (await main()).includes('Başarılı'))
await setStatus('Hazırlanıyor')
await page.waitForFunction(() => [...document.querySelectorAll('#order-next-status option')].some((o) => o.textContent === 'Kargoda'))
await page.getByLabel('Yeni durum').selectOption({ label: 'Kargoda' })
await page.getByRole('button', { name: 'Durumu güncelle' }).click()
check('shipping requires a tracking number', (await page.getByText('Kargoya vermek için takip numarası girin.').count()) === 1)
await page.getByLabel('Kargo takip numarası').fill('E2E-TRK-42')
await page.getByRole('button', { name: 'Durumu güncelle' }).click()
await page.waitForFunction(() => [...document.querySelectorAll('#order-next-status option')].some((o) => o.textContent === 'Teslim edildi'))
check('shipped with tracking; only "Teslim edildi" remains', (await page.locator('#order-next-status option').count()) === 1)
check('history lists every step', (await page.locator('.order-history li').count()) === 4)

await page.getByLabel('Dahili not').fill('Müşteri aradı')
await page.getByRole('button', { name: 'Notu kaydet' }).click()
await page.getByText('Not kaydedildi.').waitFor()
check('admin note saved', true)
await logout()

// --- müşteri güncel durumu ve takip no'yu görür ---
await login(customerEmail, PASSWORD)
await page.goto(`${base}/siparisler/${firstOrderId}`)
await page.getByText('E2E-TRK-42').waitFor()
check('customer sees tracking number and "Kargoda"', (await main()).includes('Kargoda'))
check('customer cannot cancel a shipped order', (await page.getByRole('button', { name: 'Siparişi İptal Et' }).count()) === 0)
check('admin note is hidden from the customer', !(await main()).includes('Müşteri aradı'))
await logout()

// --- kullanıcı yönetimi: devre dışı bırak / etkinleştir ---
await login(adminEmail, adminPassword)
await page.goto(`${base}/admin/kullanicilar`)
await page.getByLabel('Ara').fill(customerEmail)
await page.waitForFunction(() => document.querySelectorAll('tbody tr').length === 1)
page.once('dialog', (dialog) => dialog.accept())
await page.getByRole('button', { name: 'Devre dışı bırak' }).click()
await page.locator('.admin-badge', { hasText: 'Devre dışı' }).waitFor()
check('user disabled', true)

const probe = await browser.newPage()
await probe.goto(`${base}/giris`)
await probe.getByLabel('E-posta', { exact: true }).fill(customerEmail)
await probe.getByLabel('Parola').fill(PASSWORD)
await probe.getByRole('button', { name: 'Giriş Yap' }).click()
await probe.waitForTimeout(1200)
check('disabled user cannot log in', !probe.url().endsWith('/hesabim'))
await probe.close()

page.once('dialog', (dialog) => dialog.accept())
await page.getByRole('button', { name: 'Etkinleştir' }).click()
await page.locator('.admin-badge', { hasText: 'Aktif' }).waitFor()
check('user re-enabled', true)
const selfRow = page.locator('tbody tr', { hasText: adminEmail })
await page.getByLabel('Ara').fill(adminEmail)
await page.waitForFunction(() => document.querySelectorAll('tbody tr').length >= 1)
check('admin cannot modify own account (buttons disabled)', (await selfRow.getByRole('button', { name: 'Devre dışı bırak' }).isDisabled()))

// --- denetim kaydı ---
await page.goto(`${base}/admin/denetim`)
await page.locator('tbody td', { hasText: 'Sipariş durumu değişti' }).first().waitFor()
const rows = () => page.locator('tbody').innerText()
check('audit log shows order and user actions', (await rows()).includes('Sipariş durumu değişti') && (await rows()).includes('Kullanıcı devre dışı bırakıldı'))
await page.getByLabel('Kayıt türü').selectOption('ORDER')
await page.waitForFunction(() => !document.querySelector('tbody')?.textContent?.includes('Kullanıcı devre dışı bırakıldı'))
check('audit filter by entity type works', true)

await finish()
