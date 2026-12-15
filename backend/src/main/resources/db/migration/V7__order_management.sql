-- Sipariş yönetimi: kargo takip no, yönetici notu, güncelleme zamanı ve durum geçmişi.
ALTER TABLE orders
    ADD COLUMN tracking_number VARCHAR(60),
    ADD COLUMN admin_note      VARCHAR(1000),
    ADD COLUMN updated_at      TIMESTAMPTZ NOT NULL DEFAULT now();

UPDATE orders SET updated_at = created_at;

CREATE TABLE order_status_history (
    id          UUID PRIMARY KEY,
    order_id    UUID         NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    from_status VARCHAR(30),
    to_status   VARCHAR(30)  NOT NULL,
    note        VARCHAR(500),
    actor_id    UUID         NOT NULL REFERENCES users (id),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_order_status_history_order ON order_status_history (order_id, created_at);
CREATE INDEX idx_orders_status_created ON orders (status, created_at DESC);
CREATE INDEX idx_orders_created ON orders (created_at DESC);

-- Mevcut siparişler için başlangıç kaydı.
INSERT INTO order_status_history (id, order_id, from_status, to_status, note, actor_id, created_at)
SELECT gen_random_uuid(), id, NULL, status, 'Sipariş oluşturuldu', user_id, created_at FROM orders;
