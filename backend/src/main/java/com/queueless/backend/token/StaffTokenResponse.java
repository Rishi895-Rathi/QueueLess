package com.queueless.backend.token;

import java.util.UUID;

public record StaffTokenResponse(UUID tokenId, int tokenNumber, String customerName, TokenStatus status) {
}