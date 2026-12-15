-- DEMO VERİ: fiyatlar, açıklamalar ve görseller yer tutucudur; doğrulanmış ürün verisiyle değiştirilmelidir.

INSERT INTO products (id, slug, name, category, volume, price, image_path, image_alt, short_description, featured, created_at) VALUES
('ad230e64-e87c-59d0-9592-08ac52e06c81', 'naturel-sizma-zeytinyagi-750ml', 'Naturel Sızma Zeytinyağı', 'naturel-sizma', '750 ml', 749.00, '/images/product-sizma.svg', 'Naturel sızma zeytinyağı şişesi (yer tutucu görsel)', 'Zeytinlerin özenle işlenmesiyle elde edilen, doğal aromasını koruyan zeytinyağı. (Örnek açıklama)', TRUE, '2026-03-01T00:00:00Z'),
('86be93ec-975e-5597-9e6c-fc4685f865de', 'erken-hasat-zeytinyagi-1l', 'Erken Hasat Zeytinyağı', 'erken-hasat', '1 L', 899.00, '/images/product-erken.svg', 'Erken hasat zeytinyağı şişesi (yer tutucu görsel)', 'Zeytinlerin özenle işlenmesiyle elde edilen, doğal aromasını koruyan zeytinyağı. (Örnek açıklama)', TRUE, '2026-04-10T00:00:00Z'),
('8ac38cd2-0da5-558a-b5e8-54bcf52b3f33', 'organik-zeytinyagi-750ml', 'Organik Zeytinyağı', 'organik', '750 ml', 799.00, '/images/product-organik.svg', 'Organik zeytinyağı şişesi (yer tutucu görsel)', 'Zeytinlerin özenle işlenmesiyle elde edilen, doğal aromasını koruyan zeytinyağı. (Örnek açıklama)', TRUE, '2026-02-15T00:00:00Z'),
('bc253256-e2f2-5020-9ec3-1c4e1a06e648', 'naturel-sizma-zeytinyagi-1l', 'Naturel Sızma Zeytinyağı', 'naturel-sizma', '1 L', 849.00, '/images/product-sizma.svg', 'Naturel sızma zeytinyağı şişesi (yer tutucu görsel)', 'Zeytinlerin özenle işlenmesiyle elde edilen, doğal aromasını koruyan zeytinyağı. (Örnek açıklama)', TRUE, '2026-01-20T00:00:00Z'),
('290335fc-e585-59f6-844c-9453fa1ad19b', 'erken-hasat-zeytinyagi-5l', 'Erken Hasat Zeytinyağı', 'erken-hasat', '5 L', 3499.00, '/images/product-erken.svg', 'Erken hasat zeytinyağı büyük boy ambalaj (yer tutucu görsel)', 'Zeytinlerin özenle işlenmesiyle elde edilen, doğal aromasını koruyan zeytinyağı. (Örnek açıklama)', FALSE, '2026-05-05T00:00:00Z'),
('7815a5a7-e713-5eac-824a-515ef5fea0f6', 'organik-zeytinyagi-5l', 'Organik Zeytinyağı', 'organik', '5 L', 3299.00, '/images/product-organik.svg', 'Organik zeytinyağı büyük boy ambalaj (yer tutucu görsel)', 'Zeytinlerin özenle işlenmesiyle elde edilen, doğal aromasını koruyan zeytinyağı. (Örnek açıklama)', FALSE, '2026-05-20T00:00:00Z');

INSERT INTO product_highlights (product_id, position, text) VALUES
('ad230e64-e87c-59d0-9592-08ac52e06c81', 0, 'Soğuk sıkım'),
('ad230e64-e87c-59d0-9592-08ac52e06c81', 1, 'Katkısız'),
('ad230e64-e87c-59d0-9592-08ac52e06c81', 2, 'Doğal aroma'),
('86be93ec-975e-5597-9e6c-fc4685f865de', 0, 'Soğuk sıkım'),
('86be93ec-975e-5597-9e6c-fc4685f865de', 1, 'Katkısız'),
('86be93ec-975e-5597-9e6c-fc4685f865de', 2, 'Doğal aroma'),
('8ac38cd2-0da5-558a-b5e8-54bcf52b3f33', 0, 'Soğuk sıkım'),
('8ac38cd2-0da5-558a-b5e8-54bcf52b3f33', 1, 'Katkısız'),
('8ac38cd2-0da5-558a-b5e8-54bcf52b3f33', 2, 'Doğal aroma'),
('bc253256-e2f2-5020-9ec3-1c4e1a06e648', 0, 'Soğuk sıkım'),
('bc253256-e2f2-5020-9ec3-1c4e1a06e648', 1, 'Katkısız'),
('bc253256-e2f2-5020-9ec3-1c4e1a06e648', 2, 'Doğal aroma'),
('290335fc-e585-59f6-844c-9453fa1ad19b', 0, 'Soğuk sıkım'),
('290335fc-e585-59f6-844c-9453fa1ad19b', 1, 'Katkısız'),
('290335fc-e585-59f6-844c-9453fa1ad19b', 2, 'Doğal aroma'),
('7815a5a7-e713-5eac-824a-515ef5fea0f6', 0, 'Soğuk sıkım'),
('7815a5a7-e713-5eac-824a-515ef5fea0f6', 1, 'Katkısız'),
('7815a5a7-e713-5eac-824a-515ef5fea0f6', 2, 'Doğal aroma');
