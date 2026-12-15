CREATE TABLE products (
    id                UUID PRIMARY KEY,
    slug              VARCHAR(120)  NOT NULL UNIQUE,
    name              VARCHAR(160)  NOT NULL,
    category          VARCHAR(40)   NOT NULL,
    volume            VARCHAR(10)   NOT NULL,
    price             NUMERIC(10,2) NOT NULL CHECK (price > 0),
    image_path        VARCHAR(255)  NOT NULL,
    image_alt         VARCHAR(255)  NOT NULL,
    short_description TEXT          NOT NULL,
    featured          BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at        TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE TABLE product_highlights (
    product_id UUID         NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    position   INT          NOT NULL,
    text       VARCHAR(120) NOT NULL,
    PRIMARY KEY (product_id, position)
);

CREATE INDEX idx_products_category ON products (category);
CREATE INDEX idx_products_volume ON products (volume);
