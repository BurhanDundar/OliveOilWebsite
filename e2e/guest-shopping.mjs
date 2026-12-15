import { startScenario } from './lib.mjs'

const { browser, page, check, finish, base, consoleProblems } = await startScenario('guest-shopping')

await page.goto(base)
// add from featured card
await page.getByRole('button', { name: /Naturel Sızma Zeytinyağı 750 ml sepete ekle/ }).first().click()
check('toast shown', await page.getByRole('status').filter({ hasText: 'sepete eklendi' }).first().isVisible())
check('header count 1', (await page.getByRole('link', { name: /Sepet, 1 ürün/ }).count()) === 1)
// product detail → qty 3 → add
await page.getByRole('link', { name: 'Erken Hasat Zeytinyağı' }).first().click()
await page.waitForURL('**/products/erken-hasat-zeytinyagi-1l')
await page.getByRole('button', { name: 'Adedi artır' }).click()
await page.getByRole('button', { name: 'Adedi artır' }).click()
await page.getByRole('button', { name: 'Sepete Ekle' }).click()
check('header count 4', (await page.getByRole('link', { name: /Sepet, 4 ürün/ }).count()) === 1)
// cart
await page.goto(base + '/cart') // full reload = persistence
await page.getByText('Erken Hasat').first().waitFor()
const text = await page.locator('main').innerText()
check('persisted after reload (2 lines)', text.includes('Naturel Sızma') && text.includes('Erken Hasat'))
check('totals 749 + 3*899 = 3.446', text.includes('₺3.446'))
await page.getByRole('button', { name: 'Adedi artır' }).first().click()
check('increment updates total 749*2+2697=4.195', (await page.locator('main').innerText()).includes('₺4.195'))
await page.getByRole('button', { name: /Erken Hasat Zeytinyağı 1 L ürününü sepetten kaldır/ }).click()
check('remove → total 1.498', (await page.locator('main').innerText()).includes('₺1.498'))
await page.getByRole('button', { name: /Naturel Sızma Zeytinyağı 750 ml ürününü sepetten kaldır/ }).click()
check('empty state', await page.getByText('Sepetiniz şu an boş').isVisible())
// filters / sort / search
await page.goto(base + '/products')
await page.getByRole('checkbox', { name: 'Organik' }).check()
check('filter organik → 2', (await page.getByText('2 ürün bulundu').count()) === 1)
await page.getByRole('button', { name: 'Filtreleri Temizle' }).first().click()
await page.getByLabel('Sırala:').selectOption('price-desc')
check('sort desc first is 5L', (await page.locator('.product-card__volume').first().innerText()) === '5 L')
await page.getByRole('button', { name: 'Ara', exact: true }).click()
await page.getByLabel('Ürün ara').fill('organik')
await page.keyboard.press('Enter')
await page.waitForURL('**/products?q=organik')
await page.waitForTimeout(300); check('search organik → 2', (await page.locator('.products-page__toolbar p').innerText()).includes('2 ürün'))
// routes
for (const p of ['/about', '/blog', '/iletisim', '/checkout', '/products/yok', '/yok']) {
  await page.goto(base + p)
  check(`route ${p} renders`, (await page.locator('main').innerText()).length > 10)
}
// newsletter
await page.goto(base)
await page.getByLabel('E-posta adresi').fill('x')
await page.getByRole('button', { name: 'Abone Ol' }).click()
check('newsletter invalid error', await page.getByText('geçerli bir e-posta').isVisible())
// mobile
const m = await browser.newPage({ viewport: { width: 375, height: 800 } })
await m.goto(base)
check('mobile no h-overflow home', await m.evaluate(() => document.documentElement.scrollWidth <= innerWidth))
await m.getByRole('button', { name: 'Menüyü aç' }).click()
check('mobile menu open', await m.getByRole('navigation', { name: 'Ana menü' }).getByRole('link', { name: 'Hakkımızda' }).isVisible())
for (const p of ['/products', '/products/naturel-sizma-zeytinyagi-750ml', '/cart', '/about']) {
  await m.goto(base + p)
  if (p === '/cart') { await m.goto(base + '/products'); await m.getByRole('button', { name: /sepete ekle/ }).first().click(); await m.goto(base + '/cart'); await m.waitForTimeout(500) }
  check(`mobile no h-overflow ${p}`, await m.evaluate(() => document.documentElement.scrollWidth <= innerWidth))
  }
await m.goto(base); 
check('no console errors or warnings', consoleProblems.length === 0)
await finish()
