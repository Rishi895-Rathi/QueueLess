package com.queueless.backend.token;

import java.util.UUID;

public record JoinQueueResponse(UUID tokenId, int tokenNumber, String accessKey,
                                long peopleAhead, long estimatedWaitMinutes) {
}