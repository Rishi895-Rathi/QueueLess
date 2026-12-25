CREATE TABLE queues (
    id UUID PRIMARY KEY,
    business_id UUID NOT NULL REFERENCES businesses (id),
    name VARCHAR(100) NOT NULL,
    average_service_minutes INTEGER NOT NULL CHECK (average_service_minutes > 0),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);

CREATE UNIQUE INDEX uq_queues_business_name ON queues (business_id, LOWER(name));