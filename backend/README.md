# Zeytinova Backend

Spring Boot 4 · Java 21 · PostgreSQL · Flyway

## Çalıştırma

```bash
cp .env.example .env        # DB_PASSWORD, JWT_SECRET, STORAGE_SECRET_KEY, ADMIN_PASSWORD değerlerini değiştirin (openssl rand -base64 48)
docker compose up -d        # PostgreSQL + yerel görsel depolama (RustFS)
./mvnw spring-boot:run      # API (Flyway migrasyonları açılışta uygulanır)
./mvnw verify               # Testler (Testcontainers için Docker gerekir)
```

Sağlık kontrolü: `GET http://localhost:8080/actuator/health`

## Yapı

Feature'a göre paketleme (`product`, `auth`, `cart`, `order`); her feature kendi içinde controller → service → repository katmanlarına ayrılır.
Şema yalnızca `src/main/resources/db/migration` altındaki Flyway dosyalarıyla değişir.
`V2__seed_demo_products.sql` demo veridir.

## API (v1)

| Uç nokta | Erişim |
| --- | --- |
| `GET /api/v1/products`, `GET /api/v1/products/{slug}` | Herkese açık |
| `POST /api/v1/auth/register`, `/login`, `/refresh`, `/logout` | Herkese açık (CSRF + rate limit) |
| `GET /api/v1/auth/me` | Giriş gerekli |
| `GET /api/v1/cart`, `POST /cart/items`, `PATCH /cart/items/{productId}`, `DELETE /cart/items/{productId}` | Giriş gerekli; her kullanıcı yalnızca kendi sepetini görür |
| `POST /api/v1/orders`, `GET /orders`, `GET /orders/{id}` | Giriş gerekli; başkasının siparişi 404 döner |
| `GET /api/v1/admin/users`, `PATCH /admin/users/{id}` | **Yalnızca yönetici**: kullanıcı arama/filtre, devre dışı bırakma, rol değiştirme |
| `GET /api/v1/admin/audit-logs` | **Yalnızca yönetici**: yönetici işlemlerinin denetim kaydı |
| `GET/POST /api/v1/admin/products`, `GET/PUT /admin/products/{id}` | **Yalnızca yönetici**: ürün arama (ad/SKU, durum, kategori, stok), oluşturma, güncelleme (eski fiyat = `compareAtPrice`) |
| `PATCH /admin/products/{id}/status` | **Yalnızca yönetici**: `ACTIVE` / `DRAFT` / `ARCHIVED` (ürün silinmez, arşivlenir) |
| `POST /admin/products/{id}/stock-adjustments`, `GET .../stock-movements` | **Yalnızca yönetici**: stok düzeltme ve stok hareket geçmişi |
| `POST /admin/products/{id}/images` (multipart), `PUT .../images/order`, `PATCH/DELETE .../images/{imageId}` | **Yalnızca yönetici**: görsel yükleme, sıralama, alt metin, silme |
| `GET /api/v1/admin/orders` | **Yalnızca yönetici**: sipariş arama (`q`: sipariş no/müşteri/telefon/takip no), `status`, `from`/`to` (gün), `minTotal`/`maxTotal`, `sort`, sayfalama |
| `GET /admin/orders/{id}`, `PATCH /admin/orders/{id}/status`, `PUT /admin/orders/{id}/note` | **Yalnızca yönetici**: sipariş detayı + durum geçmişi, durum değiştirme, yönetici notu |
| `GET /api/v1/admin/dashboard?days=30` | **Yalnızca yönetici**: ciro, sipariş sayıları, günlük satış serisi, en çok satanlar, düşük stok |
| `POST /api/v1/orders/{id}/payments` | Giriş gerekli; ödemesi alınmamış kendi siparişi için ödeme başlatır, `redirectUrl` döner |
| `POST /api/v1/payments/callback` | Sağlayıcının tarayıcı dönüşü (form `token`); CSRF dışı, kendi CORS ayarı var; 303 ile `/siparisler/{id}?odeme=...` |
| `GET /api/v1/admin/orders/{id}/payments` | **Yalnızca yönetici**: siparişin ödeme denemeleri |
| `POST /api/v1/orders/{id}/cancel` | Giriş gerekli; müşteri yalnızca ödemesi alınmamış kendi siparişini iptal edebilir |

### Sipariş durumları

`PENDING_PAYMENT → PAID → PREPARING → SHIPPED → DELIVERED`; `SHIPPED`'dan önce her aşamada `CANCELLED`. Geçişler `OrderStatus` içinde tek yerde tanımlıdır, aşama atlanamaz (409). `SHIPPED` için takip numarası zorunludur. İptalde stok iade edilir (satır kilidi sayesinde eşzamanlı iki iptal stoğu iki kez iade edemez). Her geçiş `order_status_history` ve denetim kaydına yazılır. Gelir: `PAID`, `PREPARING`, `SHIPPED`, `DELIVERED` siparişlerin toplamı (mağaza saat dilimi: Europe/Istanbul).

### Ödeme

Akış: sipariş → `POST /orders/{id}/payments` → sağlayıcı sayfası → sağlayıcı callback'i → sunucu sonucu **sağlayıcıdan doğrular** (`verify`; tarayıcıya güvenilmez) → sipariş otomatik `PAID`. Yönetici `PAID` durumunu elle veremez (400).

- Sağlayıcı `PAYMENT_PROVIDER` ile seçilir: `none` (varsayılan, ödeme 503), `fake` (yalnızca yerel geliştirme/test; `COOKIE_SECURE=true` iken uygulama açılmaz), `iyzico`.
- Tutar uyuşmazlığı veya artık `PENDING_PAYMENT` olmayan siparişe gelen ödeme `REVIEW_REQUIRED` olarak kaydedilir, sipariş ödenmiş sayılmaz (yönetici panelinde görünür; iade manueldir).
- Mutabakat işi (`app.payment.reconcile-cron`, 5 dk) 5 dk–24 sa arası bekleyen ödemeleri sağlayıcıdan yeniden doğrular. Ödenmeyen siparişler `UNPAID_ORDER_EXPIRY` (varsayılan 24 sa) sonra otomatik iptal edilir ve stok iade edilir.
- `iyzico` bağdaştırıcısı (Checkout Form) derlenip bağımlılıkla yazıldı ancak **sandbox'ta henüz denenmedi**; `IYZICO_API_KEY`, `IYZICO_SECRET_KEY`, `IYZICO_BASE_URL` (sandbox: `https://sandbox-api.iyzipay.com`) gerekir. `IYZICO_IDENTITY_NUMBER` iyzico'nun zorunlu kıldığı yer tutucudur; gerçek kimlik no toplanmaz. Alıcı IP'si için proxy arkasında `FORWARD_HEADERS_STRATEGY=native` kullanın.
- Üretimde `PAYMENT_CALLBACK_URL` sağlayıcının erişebileceği genel bir adres olmalıdır (ör. `https://site/api/v1/payments/callback`).
- Yerelde: `.env` içine `PAYMENT_PROVIDER=fake`, `PAYMENT_FRONTEND_URL=http://localhost:5173`, `PAYMENT_CALLBACK_URL=http://localhost:5173/api/v1/payments/callback`. Ödeme `/odeme/test` sayfasında başarılı/başarısız seçilerek simüle edilir.

### Ürün, stok ve görsel kuralları

- Yeni ürün `DRAFT` başlar; `ACTIVE` olması için en az 1 görsel gerekir. Mağazada yalnızca `ACTIVE` ürünler görünür.
- Stok sepete eklerken ve sipariş verirken denetlenir; sipariş sırasında stok atomik düşer (yetersizse 409, sepet ve stok değişmez). Her değişiklik `stock_movements` tablosuna yazılır.
- Görseller backend üzerinden S3 uyumlu depolamaya yüklenir (JPEG/PNG/WebP, içerik imzasıyla doğrulanır, SVG yok, en fazla 5 MB, ürün başına 8 adet). Veritabanında yalnızca URL ve nesne anahtarı tutulur.
- Yerelde `docker compose up -d` PostgreSQL'in yanında S3 uyumlu depolamayı (RustFS, portlar 9000/9001) başlatır; `.env` içinde `STORAGE_*` değişkenleri gerekir (`.env.example`). `STORAGE_BUCKET` boşsa yükleme 503 döner. Üretimde AWS S3 / Cloudflare R2 gibi bir hizmet için aynı değişkenler kullanılır.

Diğer tüm yollar varsayılan olarak kapalıdır (deny by default).

## Kimlik doğrulama ve güvenlik

- **Oturum:** 15 dk'lık access JWT (`access_token`) ve 7 gün'lük refresh token (`refresh_token`), ikisi de `HttpOnly` çerez. Refresh token yalnızca `/api/v1/auth` yoluna gider.
- **Refresh rotasyonu:** Her yenilemede token değişir; DB'de yalnızca SHA-256 özeti tutulur. Kullanılmış token tekrar gelirse tüm oturum zinciri iptal edilir.
- **CSRF:** `XSRF-TOKEN` çerezi okunur, değer her state-değiştiren istekte `X-XSRF-TOKEN` başlığıyla geri gönderilir.
- **Parola:** BCrypt (cost 12), 10-72 karakter. 5 hatalı girişte hesap 15 dk kilitlenir. Hata mesajları hesap varlığını sızdırmaz.
- **JWT doğrulaması elle bağlanır:** Spring'in `oauth2ResourceServer()` ayarı bearer token'lı isteklerde CSRF'yi otomatik kapatır; token çerezden geldiği için bu koruma açık kalmalıdır. `SecurityConfig` bu yüzden `BearerTokenAuthenticationFilter`'ı kendisi ekler (`CsrfCookieHttpTest` bunu gerçek HTTP ile doğrular).
- **Sepet ve sipariş:** Fiyatlar ve toplamlar daima sunucuda hesaplanır; istemciden fiyat alınmaz. Sipariş, o anki ürün adı ve birim fiyatı kopyalar (snapshot). Sipariş oluşturma sepeti satır kilidiyle okuyup boşaltır; aynı sepetle eşzamanlı iki istekten yalnızca biri sipariş açar. Sipariş `PENDING_PAYMENT` durumunda başlar; ödeme aşağıdaki akışla alınır.
- **Rate limit:** `POST /api/v1/auth/**` için IP başına dakikada `AUTH_REQUESTS_PER_MINUTE` (varsayılan 10). Sayaçlar bellekte tutulur; çoklu instance için paylaşımlı depo gerekir.
- **Yönetici yetkisi:** `/api/v1/admin/**` yalnızca `ADMIN` rolüne açıktır. Ek olarak her admin isteğinde rol ve hesap durumu veritabanından yeniden doğrulanır (`AdminAccessInterceptor`); yetkisi alınan ya da hesabı kapatılan yönetici token'ı geçerli olsa bile hemen içeri alınmaz. Herkese açık bir yönetici oluşturma ucu yoktur: ilk yönetici, sistemde hiç yönetici yokken `ADMIN_EMAIL` / `ADMIN_PASSWORD` ortam değişkenleriyle oluşturulur (varsa hesap yükseltilir). Yönetici kendi hesabını değiştiremez; bu, sistemin yöneticisiz kalmasını da engeller.
- **Hesap devre dışı bırakma:** Devre dışı hesap giriş yapamaz, oturumları (refresh token'ları) hemen iptal edilir ve hata mesajı diğer giriş hatalarıyla aynıdır.
- **Denetim kaydı:** Yönetici işlemleri (kim, ne, ne zaman) `audit_logs` tablosuna, işlemle aynı transaction'da yazılır.
- **Bakım:** Süresi dolmuş refresh token'lar her gün 03:30'da silinir (`RefreshTokenCleanupJob`, cron `app.maintenance.token-cleanup-cron`). İptal edilmiş ama süresi dolmamış satırlar yeniden kullanım tespiti için saklanır.
- **Ortam değişkenleri:** `STORAGE_*` (görsel depolama; `.env.example`'a bakın), `JWT_SECRET` (min. 32 karakter, yoksa uygulama açılmaz), `COOKIE_SECURE` (üretimde `true`), `ALLOWED_ORIGINS`, `ADMIN_EMAIL` / `ADMIN_PASSWORD` (ilk yönetici, isteğe bağlı), `FORWARD_HEADERS_STRATEGY` (proxy arkasında `native`, aksi halde `none`).
