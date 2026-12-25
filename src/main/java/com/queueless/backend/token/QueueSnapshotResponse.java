package com.queueless.backend.token;

import java.util.List;
import java.util.UUID;

public record QueueSnapshotResponse(UUID queueId, List<Integer> calledTokens, long waitingCount) {
}