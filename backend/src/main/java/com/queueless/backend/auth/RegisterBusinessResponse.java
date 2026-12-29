package com.queueless.backend.auth;

import java.util.UUID;

public record RegisterBusinessResponse(UUID businessId, UUID userId) {
}