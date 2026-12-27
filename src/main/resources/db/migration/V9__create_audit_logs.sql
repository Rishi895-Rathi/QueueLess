CREATE TABLE audit_logs (
    id UUID PRIMARY KEY,
    business_id UUID NOT NULL REFERENCES businesses (id),
    actor_id UUID REFERENCES users (id),
    action VARCHAR(40) NOT NULL,
    entity_id UUID NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_audit_logs_business_created ON audit_logs (business_id, created_at DESC);