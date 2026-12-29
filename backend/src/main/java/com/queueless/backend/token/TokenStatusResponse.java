package com.queueless.backend.token;

public record TokenStatusResponse(int tokenNumber, String queueName, TokenStatus status,
                                  long peopleAhead, long estimatedWaitMinutes, String counterName) {
}