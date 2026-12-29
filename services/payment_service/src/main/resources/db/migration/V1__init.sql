CREATE TABLE payments (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL,
    customer_user_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,
    fulfillment_type VARCHAR(20) NOT NULL,
    amount NUMERIC(12,2) NOT NULL,
    method VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    paid_at TIMESTAMPTZ,
    CONSTRAINT uq_payments_order_id UNIQUE (order_id),
    CONSTRAINT chk_payments_fulfillment_type CHECK (fulfillment_type IN ('DELIVERY', 'PICKUP')),
    CONSTRAINT chk_payments_method CHECK (method IN ('CASH', 'SIMULATED')),
    CONSTRAINT chk_payments_status CHECK (status IN ('PENDING', 'PAID')),
    CONSTRAINT chk_payments_amount CHECK (amount > 0),
    CONSTRAINT chk_payments_cash_pickup_only CHECK (
        method <> 'CASH' OR fulfillment_type = 'PICKUP'
    ),
    CONSTRAINT chk_payments_paid_at CHECK (
        (status = 'PAID' AND paid_at IS NOT NULL)
        OR (status = 'PENDING' AND paid_at IS NULL)
    )
);

CREATE INDEX idx_payments_customer_user_id ON payments (customer_user_id);
CREATE INDEX idx_payments_branch_id ON payments (branch_id);
CREATE INDEX idx_payments_status ON payments (status);
