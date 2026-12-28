package com.queueless.backend.queue;

import java.time.LocalTime;

public record PublicQueueResponse(String businessName, String queueName, QueueStatus status,
                                  boolean acceptingCustomers, LocalTime openingTime,
                                  LocalTime closingTime) {
}