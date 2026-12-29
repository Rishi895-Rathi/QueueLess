package com.queueless.backend.analytics;

import java.time.LocalDate;
import java.util.Map;

public record AnalyticsResponse(LocalDate fromDate, long totalTokens, long served, long cancelled, long skipped,
                                double averageWaitMinutes, double averageServiceMinutes,
                                Map<Integer, Long> tokensByHour, Map<LocalDate, Long> tokensByDay) {
}