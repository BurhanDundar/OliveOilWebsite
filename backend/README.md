# Zeytinova Backend

Spring Boot 4 · Java 21 · PostgreSQL · Flyway

## Çalıştırma

```bash
cp .env.example .env        # DB_PASSWORD ve JWT_SECRET değerlerini değiştirin (openssl rand -base64 48)
docker compose up -d        # PostgreSQL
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

Diğer tüm yollar varsayılan olarak kapalıdır (deny by default).

## Kimlik doğrulama ve güvenlik

- **Oturum:** 15 dk'lık access JWT (`access_token`) ve 7 gün'lük refresh token (`refresh_token`), ikisi de `HttpOnly` çerez. Refresh token yalnızca `/api/v1/auth` yoluna gider.
- **Refresh rotasyonu:** Her yenilemede token değişir; DB'de yalnızca SHA-256 özeti tutulur. Kullanılmış token tekrar gelirse tüm oturum zinciri iptal edilir.
- **CSRF:** `XSRF-TOKEN` çerezi okunur, değer her state-değiştiren istekte `X-XSRF-TOKEN` başlığıyla geri gönderilir.
- **Parola:** BCrypt (cost 12), 10-72 karakter. 5 hatalı girişte hesap 15 dk kilitlenir. Hata mesajları hesap varlığını sızdırmaz.
- **JWT doğrulaması elle bağlanır:** Spring'in `oauth2ResourceServer()` ayarı bearer token'lı isteklerde CSRF'yi otomatik kapatır; token çerezden geldiği için bu koruma açık kalmalıdır. `SecurityConfig` bu yüzden `BearerTokenAuthenticationFilter`'ı kendisi ekler (`CsrfCookieHttpTest` bunu gerçek HTTP ile doğrular).
- **Sepet ve sipariş:** Fiyatlar ve toplamlar daima sunucuda hesaplanır; istemciden fiyat alınmaz. Sipariş, o anki ürün adı ve birim fiyatı kopyalar (snapshot). Sipariş oluşturma sepeti satır kilidiyle okuyup boşaltır; aynı sepetle eşzamanlı iki istekten yalnızca biri sipariş açar. Ödeme yoktur; sipariş `PENDING_PAYMENT` durumunda başlar.
- **Rate limit:** `POST /api/v1/auth/**` için IP başına dakikada `AUTH_REQUESTS_PER_MINUTE` (varsayılan 10). Sayaçlar bellekte tutulur; çoklu instance için paylaşımlı depo gerekir.
- **Bakım:** Süresi dolmuş refresh token'lar her gün 03:30'da silinir (`RefreshTokenCleanupJob`, cron `app.maintenance.token-cleanup-cron`). İptal edilmiş ama süresi dolmamış satırlar yeniden kullanım tespiti için saklanır.
- **Ortam değişkenleri:** `JWT_SECRET` (min. 32 karakter, yoksa uygulama açılmaz), `COOKIE_SECURE` (üretimde `true`), `ALLOWED_ORIGINS`, `FORWARD_HEADERS_STRATEGY` (proxy arkasında `native`, aksi halde `none`).
