# Zeytinova Frontend

Vite · React 19 · TypeScript · React Router. Mağaza ve yönetim paneli aynı uygulamadadır.

```bash
npm install
npm run dev      # http://localhost:5173 (/api → backend, varsayılan http://localhost:8080)
npm run lint     # oxlint
npm test         # vitest
npm run build    # tsc -b + üretim derlemesi
```

Ortam değişkenleri: `API_PROXY_TARGET` (dev sunucusunun `/api` yönlendirme hedefi), `VITE_API_BASE_URL` (API farklı alan adındaysa; aynı site rewrite'ı önerilir).

## Yapı

- `src/components`, `src/pages`, `src/state`, `src/api`, `src/utils` — mağaza. Stiller bileşenin yanındaki `.css` dosyalarında; TSX içinde stil yoktur.
- `src/admin` — yönetim paneli (`/admin/*`). `App.tsx` içinde `lazy` yüklenir; mağaza ziyaretçileri bu kodu indirmez. Kendi `api`, `components`, `pages`, `hooks`, `utils` klasörleri vardır.
  - Liste ekranlarının filtreleri URL'de tutulur (`useUrlFilters`), veri `useAdminResource` ile yüklenir.
  - Rol denetimi (`AdminLayout`) yalnızca kullanıcı deneyimi içindir; asıl yetkilendirme backend'dedir.
