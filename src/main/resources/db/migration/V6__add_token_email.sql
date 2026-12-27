ALTER TABLE queue_tokens ADD COLUMN customer_email VARCHAR(150);
ALTER TABLE queue_tokens ADD COLUMN called_notified_at TIMESTAMPTZ;