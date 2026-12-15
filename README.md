# Zeytinova

Doğal zeytinyağı e-ticaret sitesi. Tasarım referansı: `assets/design-reference.png`, uygulama yönergesi: `SKILL.md`.

## Yapı

| Klasör | Açıklama |
| --- | --- |
| `frontend/` | Vite + React + TypeScript mağaza arayüzü |
| `backend/` | Java Spring Boot REST API (PostgreSQL, JWT çerez oturumu) — ayrıntılar `backend/README.md` |

## Yerelde çalıştırma

```bash
# 1) Backend (ilk kurulum için backend/README.md'deki .env adımına bakın)
cd backend
docker compose up -d          # PostgreSQL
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

## Testler

| Katman | Komut | Kapsam |
| --- | --- | --- |
| Backend | `cd backend && ./mvnw verify` | Entegrasyon testleri (Testcontainers ile gerçek PostgreSQL; Docker çalışıyor olmalı) |
| Frontend | `cd frontend && npm test` | Sepet reducer'ı, doğrulayıcılar, filtreleme, HTTP istemcisi (CSRF, oturum yenileme) |
| Uçtan uca | `cd e2e && npm install && npm test` | Gerçek tarayıcıda misafir alışverişi, kayıt/giriş + sunucu sepeti, ödeme ve sipariş |

Uçtan uca testler için backend (`:8080`) ve frontend dev sunucusu (`:5173`) açık olmalıdır. `BASE_URL` ve `CHROME_PATH` ortam değişkenleriyle ayarlanabilir; testler her seferinde yeni kullanıcı oluşturur, yerel veritabanında test kullanıcıları birikir. GitHub'da `.github/workflows/ci.yml` her push ve pull request'te backend `verify` ile frontend `lint`, `test`, `build` adımlarını çalıştırır.

## Üretim notları

- Çerezler `HttpOnly` ve `SameSite=Lax` olduğundan frontend ve API **aynı site** altında sunulmalıdır. Vercel'de `frontend/vercel.json` içine, SPA kuralından **önce** bir `/api/*` rewrite'ı eklenir:
  `{ "source": "/api/:path*", "destination": "https://<backend-adresiniz>/api/:path*" }`
- Backend'de `COOKIE_SECURE=true`, güçlü `JWT_SECRET` ve gerçek `ALLOWED_ORIGINS` ayarlanmalıdır. Reverse proxy arkasında `FORWARD_HEADERS_STRATEGY=native` verilir (gerçek istemci IP'si rate limit için gerekir); doğrudan internete açıksa varsayılan `none` kalmalıdır.
- Backend için `backend/Dockerfile` hazırdır: `docker build -t zeytinova-backend backend`. İmaj root olmayan kullanıcıyla çalışır, sırlar imaja girmez; `JWT_SECRET`, `DB_*` vb. çalışma zamanında ortam değişkeniyle verilir.
- API farklı bir alan adındaysa frontend'e `VITE_API_BASE_URL` verilebilir; ancak üçüncü taraf çerez kısıtları nedeniyle rewrite yöntemi önerilir.

## Notlar

- Ürün verisi, fiyatlar ve görseller **demo/yer tutucu** içeriktir (backend `V2__seed_demo_products.sql`, `frontend/public/images/`).
- Ödeme entegrasyonu yoktur. `/checkout` teslimat adresini alıp siparişi `PENDING_PAYMENT` durumunda oluşturur; siparişler `/siparisler/:id` ve hesap sayfasında görülür. Ödeme eklendiğinde `OrderStatus` genişletilir.
- Sepet: giriş yapılmamışsa tarayıcıda (`localStorage`), giriş yapılmışsa sunucuda tutulur. Girişte misafir sepeti sunucu sepetine eklenir.
