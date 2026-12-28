CREATE TABLE counters (
    id UUID PRIMARY KEY,
    queue_id UUID NOT NULL REFERENCES queues (id),
    name VARCHAR(50) NOT NULL,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE UNIQUE INDEX uq_counters_queue_name ON counters (queue_id, LOWER(name));

ALTER TABLE queue_tokens ADD COLUMN counter_id UUID REFERENCES counters (id);

CREATE UNIQUE INDEX uq_one_called_per_counter
    ON queue_tokens (counter_id, service_date)
    WHERE status = 'CALLED';