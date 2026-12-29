ALTER TABLE payments
    ADD COLUMN provider VARCHAR(20),
    ADD COLUMN provider_reference VARCHAR(80),
    ADD COLUMN checkout_url VARCHAR(500),
    ADD COLUMN failed_at TIMESTAMPTZ;

UPDATE payments
SET provider = method,
    provider_reference = CASE
        WHEN method = 'SIMULATED' THEN 'legacy-sim-' || id
        ELSE provider_reference
    END
WHERE provider IS NULL;

ALTER TABLE payments
    ALTER COLUMN provider SET NOT NULL;

ALTER TABLE payments
    DROP CONSTRAINT chk_payments_status,
    DROP CONSTRAINT chk_payments_paid_at,
    DROP CONSTRAINT uq_payments_order_id;

ALTER TABLE payments
    ADD CONSTRAINT chk_payments_status CHECK (status IN ('PENDING', 'PAID', 'FAILED')),
    ADD CONSTRAINT chk_payments_provider CHECK (provider IN ('CASH', 'SIMULATED')),
    ADD CONSTRAINT chk_payments_paid_at CHECK (
        (status = 'PAID' AND paid_at IS NOT NULL AND failed_at IS NULL)
        OR (status = 'PENDING' AND paid_at IS NULL AND failed_at IS NULL)
        OR (status = 'FAILED' AND paid_at IS NULL AND failed_at IS NOT NULL)
    );

CREATE UNIQUE INDEX uq_payments_active_order_id
    ON payments (order_id)
    WHERE status <> 'FAILED';

CREATE UNIQUE INDEX uq_payments_provider_reference
    ON payments (provider_reference)
    WHERE provider_reference IS NOT NULL;
