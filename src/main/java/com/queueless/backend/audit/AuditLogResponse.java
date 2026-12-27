package com.queueless.backend.audit;

import java.time.Instant;
import java.util.UUID;

public record AuditLogResponse(String action, UUID entityId, String actorName, Instant createdAt) {
}