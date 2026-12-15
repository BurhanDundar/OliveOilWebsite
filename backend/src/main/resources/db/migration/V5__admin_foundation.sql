-- Devre dışı bırakılan hesap giriş yapamaz ve oturumları iptal edilir.
ALTER TABLE users ADD COLUMN enabled BOOLEAN NOT NULL DEFAULT TRUE;

-- Yönetici işlemlerinin denetim kaydı. actor_email, kullanıcı silinse bile kaydın okunabilir kalması için kopyalanır.
CREATE TABLE audit_logs (
    id          UUID PRIMARY KEY,
    actor_id    UUID         NOT NULL,
    actor_email VARCHAR(254) NOT NULL,
    action      VARCHAR(60)  NOT NULL,
    entity_type VARCHAR(40)  NOT NULL,
    entity_id   VARCHAR(64),
    details     VARCHAR(1000),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_audit_logs_created ON audit_logs (created_at DESC);
CREATE INDEX idx_audit_logs_entity ON audit_logs (entity_type, entity_id);
