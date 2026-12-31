package com.queueless.backend.counter;

import java.util.UUID;

public record CounterResponse(UUID id, String name, boolean active, boolean paused) {
}