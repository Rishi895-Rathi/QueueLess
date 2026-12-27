package com.queueless.backend.token;

public enum TokenStatus {
    WAITING,
    CALLED,
    SERVED,
    SKIPPED,
    CANCELLED,
    EXPIRED
}