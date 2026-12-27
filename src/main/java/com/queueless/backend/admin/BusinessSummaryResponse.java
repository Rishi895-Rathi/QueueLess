package com.queueless.backend.admin;

import com.queueless.backend.business.BusinessCategory;
import com.queueless.backend.business.BusinessStatus;

import java.time.Instant;
import java.util.UUID;

public record BusinessSummaryResponse(UUID id, String name, BusinessCategory category, String phone,
                                      BusinessStatus status, Instant createdAt) {
}