package com.queueless.backend.queue;

import java.util.UUID;

public record QueueResponse(UUID id, String name, int averageServiceMinutes, QueueStatus status) {
}