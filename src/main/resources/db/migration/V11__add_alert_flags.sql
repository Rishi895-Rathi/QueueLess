ALTER TABLE queue_tokens ADD COLUMN approaching_notified_at TIMESTAMPTZ;
ALTER TABLE queue_tokens ADD COLUMN closed_notified_at TIMESTAMPTZ;