-- Sepet: kullanıcı başına her ürün için tek satır (adet birikir).
CREATE TABLE cart_items (
    id         UUID PRIMARY KEY,
    user_id    UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    product_id UUID        NOT NULL REFERENCES products (id),
    quantity   INT         NOT NULL CHECK (quantity BETWEEN 1 AND 99),
    added_at   TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (user_id, product_id)
);

-- Sipariş: oluşturulduğu andaki fiyat ve ürün adı satırlara kopyalanır (snapshot).
CREATE TABLE orders (
    id                UUID PRIMARY KEY,
    user_id           UUID          NOT NULL REFERENCES users (id),
    status            VARCHAR(30)   NOT NULL,
    total             NUMERIC(12, 2) NOT NULL CHECK (total >= 0),
    ship_full_name    VARCHAR(100)  NOT NULL,
    ship_phone        VARCHAR(20)   NOT NULL,
    ship_city         VARCHAR(60)   NOT NULL,
    ship_district     VARCHAR(60)   NOT NULL,
    ship_address_line VARCHAR(300)  NOT NULL,
    ship_postal_code  VARCHAR(5),
    created_at        TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE INDEX idx_orders_user_created ON orders (user_id, created_at DESC);

CREATE TABLE order_items (
    id           UUID PRIMARY KEY,
    order_id     UUID           NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    product_id   UUID           NOT NULL REFERENCES products (id),
    product_name VARCHAR(255)   NOT NULL,
    unit_price   NUMERIC(10, 2) NOT NULL CHECK (unit_price >= 0),
    quantity     INT            NOT NULL CHECK (quantity BETWEEN 1 AND 99)
);

CREATE INDEX idx_order_items_order ON order_items (order_id);
