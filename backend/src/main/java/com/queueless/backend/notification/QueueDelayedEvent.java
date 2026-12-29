package com.queueless.backend.notification;

import java.util.UUID;

public record QueueDelayedEvent(UUID queueId, int minutes) {
}