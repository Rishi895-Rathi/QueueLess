package com.queueless.backend.token;

import java.util.UUID;

public record QueueChangedEvent(UUID queueId) {
}