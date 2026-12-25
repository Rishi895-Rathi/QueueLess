package com.queueless.backend.business;

import java.util.UUID;

public record BusinessResponse(UUID id, String name, BusinessCategory category, String phone, BusinessStatus status) {
}