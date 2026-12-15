-- Ürün yönetimi: SKU, durum, stok, indirim (eski fiyat), uzun açıklama, çoklu görsel, stok hareketleri.

ALTER TABLE products
    ADD COLUMN sku                 VARCHAR(40),
    ADD COLUMN description         TEXT,
    ADD COLUMN status              VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE',
    ADD COLUMN compare_at_price    NUMERIC(10,2),          -- indirim öncesi (üstü çizili) fiyat
    ADD COLUMN stock_quantity      INT           NOT NULL DEFAULT 0,
    ADD COLUMN low_stock_threshold INT           NOT NULL DEFAULT 5,
    ADD COLUMN updated_at          TIMESTAMPTZ   NOT NULL DEFAULT now();

-- Demo ürünlere SKU ve başlangıç stoğu verilir.
UPDATE products
SET sku = 'ZYT-' || upper(substr(replace(id::text, '-', ''), 1, 6)),
    stock_quantity = 100;

ALTER TABLE products
    ALTER COLUMN sku SET NOT NULL,
    ADD CONSTRAINT uq_products_sku UNIQUE (sku),
    ADD CONSTRAINT chk_products_stock CHECK (stock_quantity >= 0),
    ADD CONSTRAINT chk_products_low_stock CHECK (low_stock_threshold >= 0),
    ADD CONSTRAINT chk_products_compare_price CHECK (compare_at_price IS NULL OR compare_at_price > price),
    ADD CONSTRAINT chk_products_status CHECK (status IN ('ACTIVE', 'DRAFT', 'ARCHIVED'));

CREATE INDEX idx_products_status ON products (status);

-- Görseller: storage_key doluysa bulut depolamadaki nesnedir, boşsa uygulamayla gelen statik (demo) görseldir.
CREATE TABLE product_images (
    id          UUID PRIMARY KEY,
    product_id  UUID         NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    url         VARCHAR(500) NOT NULL,
    storage_key VARCHAR(200),
    alt_text    VARCHAR(255) NOT NULL,
    position    INT          NOT NULL
);

CREATE INDEX idx_product_images_product ON product_images (product_id, position);

INSERT INTO product_images (id, product_id, url, storage_key, alt_text, position)
SELECT gen_random_uuid(), id, image_path, NULL, image_alt, 0 FROM products;

ALTER TABLE products DROP COLUMN image_path, DROP COLUMN image_alt;

-- Demo indirim: eski fiyat yeni fiyattan yüksek olmalıdır.
UPDATE products SET compare_at_price = 3799.00 WHERE slug = 'erken-hasat-zeytinyagi-5l';

-- Her stok değişiminin kaydı: kim, neden, ne kadar. Silinmez, yalnızca eklenir.
CREATE TABLE stock_movements (
    id          UUID PRIMARY KEY,
    product_id  UUID         NOT NULL REFERENCES products (id),
    delta       INT          NOT NULL CHECK (delta <> 0),
    stock_after INT          NOT NULL CHECK (stock_after >= 0),
    reason      VARCHAR(30)  NOT NULL,
    note        VARCHAR(255),
    actor_id    UUID,
    order_id    UUID,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_stock_movements_product ON stock_movements (product_id, created_at DESC);

INSERT INTO stock_movements (id, product_id, delta, stock_after, reason, note)
SELECT gen_random_uuid(), id, stock_quantity, stock_quantity, 'INITIAL', 'Başlangıç stoğu' FROM products;
