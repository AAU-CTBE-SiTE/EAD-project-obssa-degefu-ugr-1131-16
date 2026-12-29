CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    customer_user_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,
    fulfillment_type VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'UNPAID',
    saved_address_id BIGINT,
    delivery_street_address VARCHAR(255),
    delivery_sub_city VARCHAR(80),
    delivery_latitude DOUBLE PRECISION,
    delivery_longitude DOUBLE PRECISION,
    subtotal NUMERIC(12,2) NOT NULL,
    delivery_fee NUMERIC(12,2) NOT NULL DEFAULT 0,
    total NUMERIC(12,2) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_orders_fulfillment_type CHECK (fulfillment_type IN ('DELIVERY', 'PICKUP')),
    CONSTRAINT chk_orders_status CHECK (status IN (
        'PENDING', 'CONFIRMED', 'PREPARING', 'READY',
        'OUT_FOR_DELIVERY', 'DELIVERED', 'COMPLETED', 'CANCELLED'
    )),
    CONSTRAINT chk_orders_payment_status CHECK (payment_status IN ('UNPAID', 'PAID')),
    CONSTRAINT chk_orders_delivery_address CHECK (
        (
            fulfillment_type = 'PICKUP'
            AND saved_address_id IS NULL
            AND delivery_street_address IS NULL
            AND delivery_sub_city IS NULL
            AND delivery_latitude IS NULL
            AND delivery_longitude IS NULL
        )
        OR (
            fulfillment_type = 'DELIVERY'
            AND delivery_street_address IS NOT NULL
            AND delivery_sub_city IS NOT NULL
            AND delivery_latitude IS NOT NULL
            AND delivery_longitude IS NOT NULL
        )
    )
);

CREATE INDEX idx_orders_customer_user_id ON orders(customer_user_id);
CREATE INDEX idx_orders_branch_id ON orders(branch_id);
CREATE INDEX idx_orders_status ON orders(status);

CREATE TABLE order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders(id),
    food_item_id BIGINT NOT NULL,
    sku VARCHAR(40) NOT NULL,
    name VARCHAR(120) NOT NULL,
    unit_price NUMERIC(12,2) NOT NULL,
    quantity INT NOT NULL,
    line_total NUMERIC(12,2) NOT NULL,
    CONSTRAINT chk_order_items_quantity CHECK (quantity > 0)
);

CREATE INDEX idx_order_items_order_id ON order_items(order_id);
