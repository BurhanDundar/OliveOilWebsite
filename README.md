# Zeytinova

Doğal zeytinyağı e-ticaret sitesi. Tasarım referansı: `assets/design-reference.png`, uygulama yönergesi: `SKILL.md`.

## Yapı

| Klasör | Açıklama |
| --- | --- |
| `frontend/` | Vite + React + TypeScript mağaza arayüzü ve yönetim paneli (`/admin`, ayrı lazy paket) |
| `backend/` | Java Spring Boot REST API (PostgreSQL, JWT çerez oturumu) — ayrıntılar `backend/README.md` |

## Yerelde çalıştırma

```bash
# 1) Backend (ilk kurulum için backend/README.md'deki .env adımına bakın)
cd backend
docker compose up -d          # PostgreSQL + yerel görsel depolama (S3 uyumlu RustFS, :9000)
./mvnw spring-boot:run        # http://localhost:8080

# 2) Frontend (ayrı terminal)
cd frontend
npm install
npm run dev                   # http://localhost:5173, /api istekleri backend'e yönlenir
npm run lint                  # oxlint
npm test                      # birim testleri (vitest)
npm run build                 # tip kontrolü + üretim derlemesi
```

Geliştirmede Vite, `/api` isteklerini `localhost:8080`'e proxy'ler; böylece tarayıcı için tek origin olur ve oturum çerezleri sorunsuz çalışır.

## Yönetim paneli

Yönetici hesabıyla giriş yaptıktan sonra **Hesabım → Yönetim Paneli** (`/admin`):

| Bölüm | Neler yapılır |
| --- | --- |
| Genel Bakış | Ciro, sipariş, ortalama sepet, günlük satış grafiği, sipariş durumları, düşük stok, en çok satanlar |
| Siparişler | Arama/filtre, durum akışı (ödeme → hazırlık → kargo → teslim / iptal), kargo takip no, dahili not, durum geçmişi |
| Ürünler | Arama/filtre, fiyat ve indirim (eski fiyat), stok düzeltme ve geçmişi, görsel yükleme/sıralama, yayınla/taslak/arşiv |
| Kullanıcılar | Arama, devre dışı bırakma, yönetici yetkisi verme/alma |
| Denetim Kaydı | Yöneticilerin yaptığı tüm değişiklikler |

İlk yönetici hesabı, `backend/.env` içindeki `ADMIN_EMAIL` / `ADMIN_PASSWORD` ile **sistemde hiç yönetici yokken** açılışta oluşturulur (herkese açık bir yönetici oluşturma ucu yoktur). Yetkilendirme API'de uygulanır; arayüzdeki rol denetimi yalnızca kullanıcı deneyimi içindir. Ayrıntı: `backend/README.md`.

## Testler

| Katman | Komut | Kapsam |
| --- | --- | --- |
| Backend | `cd backend && ./mvnw verify` | Entegrasyon testleri (Testcontainers ile gerçek PostgreSQL; Docker çalışıyor olmalı) |
| Frontend | `cd frontend && npm test` | Sepet reducer'ı, doğrulayıcılar, filtreleme, HTTP istemcisi (CSRF, oturum yenileme) |
| Uçtan uca | `cd e2e && npm install && npm test` | Gerçek tarayıcıda misafir alışverişi, kayıt/giriş + sunucu sepeti, ödeme ve sipariş |
| Uçtan uca (yönetim) | `cd e2e && E2E_ADMIN_EMAIL=… E2E_ADMIN_PASSWORD=… npm run test:admin` | Yönetim paneli erişimi, ürün oluşturma/görsel/stok/arşiv, sipariş yönetimi (durum akışı, takip no, iptal), kullanıcı yönetimi, denetim kaydı ve mağazada indirim gösterimi (depolama + yönetici hesabı gerekir; kimlik doğrulama hız sınırı nedeniyle senaryoları arka arkaya değil, aralıklı çalıştırın) |

Uçtan uca testler için backend (`:8080`) ve frontend dev sunucusu (`:5173`) açık olmalıdır (yönetim senaryoları için ayrıca depolama konteyneri). Başka bir port kullanıyorsanız backend'e `ALLOWED_ORIGINS`, Vite'a `API_PROXY_TARGET` verin. `BASE_URL` ve `CHROME_PATH` ortam değişkenleriyle ayarlanabilir; testler her seferinde yeni kullanıcı oluşturur, yerel veritabanında test kullanıcıları birikir. GitHub'da `.github/workflows/ci.yml` her push ve pull request'te backend `verify` ile frontend `lint`, `test`, `build` adımlarını çalıştırır.

## Üretim notları

- Çerezler `HttpOnly` ve `SameSite=Lax` olduğundan frontend ve API **aynı site** altında sunulmalıdır. Vercel'de `frontend/vercel.json` içine, SPA kuralından **önce** bir `/api/*` rewrite'ı eklenir:
  `{ "source": "/api/:path*", "destination": "https://<backend-adresiniz>/api/:path*" }`
- Backend'de `COOKIE_SECURE=true`, güçlü `JWT_SECRET` ve gerçek `ALLOWED_ORIGINS` ayarlanmalıdır. Reverse proxy arkasında `FORWARD_HEADERS_STRATEGY=native` verilir (gerçek istemci IP'si rate limit için gerekir); doğrudan internete açıksa varsayılan `none` kalmalıdır.
- Backend için `backend/Dockerfile` hazırdır: `docker build -t zeytinova-backend backend`. İmaj root olmayan kullanıcıyla çalışır, sırlar imaja girmez; `JWT_SECRET`, `DB_*` vb. çalışma zamanında ortam değişkeniyle verilir.
- API farklı bir alan adındaysa frontend'e `VITE_API_BASE_URL` verilebilir; ancak üçüncü taraf çerez kısıtları nedeniyle rewrite yöntemi önerilir.

## Notlar

- Ürün verisi, fiyatlar ve görseller **demo/yer tutucu** içeriktir (backend `V2__seed_demo_products.sql`, `frontend/public/images/`).
- Ödeme `PAYMENT_PROVIDER` ile seçilen sağlayıcı üzerinden alınır; sonuç sunucuda sağlayıcıdan doğrulanır ve sipariş otomatik `PAID` olur (elle `PAID` kapalıdır). Yerelde `fake` sağlayıcı, gerçek kullanımda iyzico (bağdaştırıcı sandbox'ta henüz denenmedi). Ayrıntı: `backend/README.md` → Ödeme. Müşteri, ödemesi alınmamış siparişini iptal edebilir; 24 saatte ödenmeyen sipariş otomatik iptal edilir.
- Ürün görselleri backend üzerinden S3 uyumlu depolamaya yüklenir (yerelde RustFS, üretimde S3/R2 vb.); veritabanında yalnızca URL tutulur.
- Sepet: giriş yapılmamışsa tarayıcıda (`localStorage`), giriş yapılmışsa sunucuda tutulur. Girişte misafir sepeti sunucu sepetine eklenir.
