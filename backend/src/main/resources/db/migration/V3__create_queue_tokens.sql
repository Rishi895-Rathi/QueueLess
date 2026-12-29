CREATE TABLE queue_tokens (
    id UUID PRIMARY KEY,
    queue_id UUID NOT NULL REFERENCES queues (id),
    service_date DATE NOT NULL,
    token_number INTEGER NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    customer_phone VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL,
    access_key_hash VARCHAR(64) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    UNIQUE (queue_id, service_date, token_number)
);

CREATE UNIQUE INDEX uq_active_token_per_phone
    ON queue_tokens (queue_id, service_date, customer_phone)
    WHERE status IN ('WAITING', 'CALLED');