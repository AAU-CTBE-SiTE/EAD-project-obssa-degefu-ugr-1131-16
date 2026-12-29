ALTER TABLE payments
    ADD COLUMN idempotency_key VARCHAR(80),
    ADD COLUMN idempotency_request_hash VARCHAR(64);

UPDATE payments
SET idempotency_key = 'legacy-' || id,
    idempotency_request_hash = REPEAT('0', 64)
WHERE idempotency_key IS NULL;

ALTER TABLE payments
    ALTER COLUMN idempotency_key SET NOT NULL,
    ALTER COLUMN idempotency_request_hash SET NOT NULL;

CREATE UNIQUE INDEX uq_payments_customer_idempotency_key
    ON payments (customer_user_id, idempotency_key);
