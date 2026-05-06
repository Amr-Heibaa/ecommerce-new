CREATE TABLE products (
                          id             BIGSERIAL PRIMARY KEY,
                          name           VARCHAR(200)   NOT NULL,
                          description    TEXT,
                          price          NUMERIC(10, 2) NOT NULL CHECK (price > 0),
                          stock_quantity INT            NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
                          image_url      VARCHAR(500),
                          category_id    BIGINT         REFERENCES categories(id) ON DELETE SET NULL,
                          active         BOOLEAN        NOT NULL DEFAULT TRUE,
                          created_at     TIMESTAMP      NOT NULL DEFAULT NOW(),
                          updated_at     TIMESTAMP      NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_products_active   ON products(active);
CREATE INDEX idx_products_name     ON products USING gin(to_tsvector('english', name));