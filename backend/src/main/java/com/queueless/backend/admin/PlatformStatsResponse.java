package com.queueless.backend.admin;

public record PlatformStatsResponse(long totalBusinesses, long activeBusinesses,
                                    long totalQueues, long totalTokens) {
}