-- Ödeme denemeleri. Bir sipariş için birden fazla deneme olabilir (başarısız/terk edilmiş).
CREATE TABLE payments (
    id             UUID PRIMARY KEY,
    order_id       UUID           NOT NULL REFERENCES orders (id),
    provider       VARCHAR(20)    NOT NULL,
    provider_token VARCHAR(200)   NOT NULL UNIQUE,
    amount         NUMERIC(12, 2) NOT NULL CHECK (amount > 0),
    status         VARCHAR(30)    NOT NULL,
    failure_reason VARCHAR(500),
    created_at     TIMESTAMPTZ    NOT NULL,
    completed_at   TIMESTAMPTZ
);

CREATE INDEX idx_payments_order ON payments (order_id, created_at DESC);
CREATE INDEX idx_payments_initiated ON payments (created_at) WHERE status = 'INITIATED';
