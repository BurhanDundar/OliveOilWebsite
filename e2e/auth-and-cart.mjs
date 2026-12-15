import { startScenario } from './lib.mjs'

const { browser, page, check, finish, base, consoleProblems } = await startScenario('auth-and-cart')
const reqs = []
page.on('request', (r) => r.url().includes('/api/v1/') && reqs.push(r.method() + ' ' + new URL(r.url()).pathname))
const main = () => page.locator('main').innerText()
const email = `e2e-${Date.now()}@example.com`

// guest basket: 2x sizma 750 (749) + 1x erken 1L (899)
await page.goto(base)
await page.getByRole('button', { name: /Naturel Sızma Zeytinyağı 750 ml sepete ekle/ }).first().click()
await page.getByRole('button', { name: /Naturel Sızma Zeytinyağı 750 ml sepete ekle/ }).first().click()
await page.getByRole('button', { name: /Erken Hasat Zeytinyağı 1 L sepete ekle/ }).first().click()
check('guest count 3', (await page.getByRole('link', { name: /Sepet, 3 ürün/ }).count()) === 1)
check('guest made no cart API calls', !reqs.some((r) => r.includes('/cart')))

// logged-out account redirect
await page.goto(base + '/hesabim'); await page.waitForURL('**/giris')
check('hesabim redirects to /giris when logged out', true)

// register validation
await page.goto(base + '/kayit')
await page.getByRole('button', { name: 'Kayıt Ol' }).click()
check('client validation errors', (await page.getByText('Ad soyad en az 2').count()) === 1 && (await page.getByText('Parola 10-72').count()) === 1)
await page.getByLabel('Ad Soyad').fill('E2E Kullanıcı')
await page.getByLabel('E-posta', { exact: true }).fill(email)
await page.getByLabel('Parola').fill('short')
await page.getByRole('button', { name: 'Kayıt Ol' }).click()
check('short password blocked client side', (await page.getByText('Parola 10-72').count()) === 1)

// register OK -> merge
await page.getByLabel('Parola').fill('correct-horse-battery')
await page.getByRole('button', { name: 'Kayıt Ol' }).click()
await page.waitForURL('**/hesabim')
check('account page shows user', (await main()).includes(email))
await page.waitForTimeout(800)
check('header count 3 after merge (not doubled)', (await page.getByRole('link', { name: /Sepet, 3 ürün/ }).count()) === 1)
const cookies = await page.context().cookies()
const access = cookies.find((c) => c.name === 'access_token')
check('access_token cookie is HttpOnly', access?.httpOnly === true)
check('tokens not in localStorage', !(await page.evaluate(() => JSON.stringify(localStorage))).match(/eyJ/))
check('guest cart emptied locally', (await page.evaluate(() => localStorage.getItem('TurkseverOliveOil-cart'))) === '[]')

await page.goto(base + '/cart')
await page.getByText('Erken Hasat').first().waitFor()
let t = await main()
check('server totals 2*749+899 = 2.397', t.includes('₺2.397'))

// server mutations
await page.getByRole('button', { name: 'Adedi artır' }).first().click()
await page.waitForTimeout(600)
check('qty+ via API → 3.146', (await main()).includes('₺3.146'))
await page.reload(); await page.getByText('Erken Hasat').first().waitFor()
check('persisted on server after reload', (await main()).includes('₺3.146'))

// cart survives logout/login
await page.goto(base + '/hesabim')
await page.getByRole('button', { name: 'Çıkış Yap' }).click()
await page.waitForTimeout(500)
await page.goto(base + '/cart'); await page.waitForTimeout(500)
check('after logout cart is guest-empty', (await page.getByText('Sepetiniz şu an boş').count()) === 1)
await page.goto(base + '/hesabim'); await page.waitForURL('**/giris')
await page.getByLabel('E-posta', { exact: true }).fill(email)
await page.getByLabel('Parola').fill('wrong-password-123')
await page.getByRole('button', { name: 'Giriş Yap' }).click()
await page.waitForTimeout(600)
check('wrong password shows server error', (await page.locator('.auth-form__error').innerText()).length > 5)
await page.getByLabel('Parola').fill('correct-horse-battery')
await page.getByRole('button', { name: 'Giriş Yap' }).click()
await page.waitForURL('**/hesabim')
await page.goto(base + '/cart'); await page.getByText('Erken Hasat').first().waitFor()
check('server cart restored after login → 3.146', (await main()).includes('₺3.146'))

// remove via API
await page.getByRole('button', { name: /Erken Hasat Zeytinyağı 1 L ürününü sepetten kaldır/ }).click()
await page.waitForTimeout(600)
check('remove via API → 2.247', (await main()).includes('₺2.247'))

// expired access token -> silent refresh
await page.context().clearCookies({ name: 'access_token' })
await page.getByRole('button', { name: 'Adedi artır' }).first().click()
await page.waitForTimeout(900)
check('silent refresh after access token loss → 2.996', (await main()).includes('₺2.996'))
check('refresh call happened', reqs.includes('POST /api/v1/auth/refresh'))

// session restore after reload
await page.reload(); await page.waitForTimeout(800)
check('header count after reload = 4', (await page.getByRole('link', { name: /Sepet, 4 ürün/ }).count()) === 1)

// session expiry (both cookies gone)
await page.context().clearCookies()
await page.getByRole('button', { name: 'Adedi artır' }).first().click()
await page.waitForTimeout(900)
check('expired session toast', (await page.getByText('Oturumunuzun süresi doldu').count()) === 1)

await finish()
