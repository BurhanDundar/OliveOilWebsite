# Zeytinova

Doğal zeytinyağı e-ticaret sitesi. Tasarım referansı: `assets/design-reference.png`, uygulama yönergesi: `SKILL.md`.

## Yapı

| Klasör | Açıklama |
| --- | --- |
| `frontend/` | Vite + React + TypeScript mağaza arayüzü |
| `backend/` | Henüz oluşturulmadı (sonraki adım) |

## Frontend'i çalıştırma

```bash
cd frontend
npm install
npm run dev      # geliştirme sunucusu
npm run lint     # oxlint
npm run build    # tip kontrolü + üretim derlemesi
```

## Notlar

- Ürün verisi, fiyatlar ve görseller **demo/yer tutucu** içeriktir (`frontend/src/data/products.ts`, `frontend/public/images/`).
- Ödeme entegrasyonu yoktur; `/checkout` yer tutucu sayfadır.
- Sepet şimdilik tarayıcıda (`localStorage`) saklanır.
