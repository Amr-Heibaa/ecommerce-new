CREATE TABLE orders (
                        id                BIGSERIAL PRIMARY KEY,
                        user_id           BIGINT         NOT NULL REFERENCES users(id),
                        status            VARCHAR(30)    NOT NULL DEFAULT 'PENDING',
                        total_amount      NUMERIC(10, 2) NOT NULL,
                        shipping_address  VARCHAR(300),
                        payment_intent_id VARCHAR(100),
                        created_at        TIMESTAMP      NOT NULL DEFAULT NOW(),
                        updated_at        TIMESTAMP      NOT NULL DEFAULT NOW()
);

CREATE TABLE order_items (
                             id          BIGSERIAL PRIMARY KEY,
                             order_id    BIGINT         NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
                             product_id  BIGINT         NOT NULL REFERENCES products(id),
                             quantity    INT            NOT NULL CHECK (quantity > 0),
                             unit_price  NUMERIC(10, 2) NOT NULL
);

CREATE INDEX idx_orders_user   ON orders(user_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_order_items   ON order_items(order_id);