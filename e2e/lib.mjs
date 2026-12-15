import { chromium } from 'playwright-core'

export const BASE_URL = process.env.BASE_URL ?? 'http://localhost:5173'

/** Her senaryo tek tarayıcıyla çalışır; başarısız kontrol varsa süreç sıfırdan farklı kodla biter. */
export const startScenario = async (name) => {
  const browser = await chromium.launch({
    // CHROME_PATH verilmezse sistemdeki Chrome kullanılır.
    ...(process.env.CHROME_PATH ? { executablePath: process.env.CHROME_PATH } : { channel: 'chrome' }),
    headless: true,
  })
  const page = await browser.newPage({ viewport: { width: 1280, height: 900 } })
  const pageErrors = []
  const consoleProblems = []
  page.on('pageerror', (error) => pageErrors.push(String(error)))
  page.on('console', (message) => ['error', 'warning'].includes(message.type()) && consoleProblems.push(message.text()))

  let failures = 0
  const check = (label, ok) => {
    if (!ok) failures++
    console.log(ok ? 'PASS' : 'FAIL', label)
  }

  const finish = async () => {
    check('no uncaught page errors', pageErrors.length === 0)
    await browser.close()
    console.log(`\n${name}: ${failures === 0 ? 'OK' : `${failures} FAILED`}`)
    process.exit(failures === 0 ? 0 : 1)
  }

  return { browser, page, check, finish, base: BASE_URL, pageErrors, consoleProblems }
}
