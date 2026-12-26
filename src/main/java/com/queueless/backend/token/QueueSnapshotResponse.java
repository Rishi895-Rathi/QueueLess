package com.queueless.backend.token;

import com.queueless.backend.queue.QueueStatus;

import java.util.List;
import java.util.UUID;

public record QueueSnapshotResponse(UUID queueId, QueueStatus status,
                                    List<Integer> calledTokens, long waitingCount) {
}