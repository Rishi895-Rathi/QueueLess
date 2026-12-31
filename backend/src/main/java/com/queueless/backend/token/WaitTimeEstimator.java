package com.queueless.backend.token;

import com.queueless.backend.queue.ServiceQueue;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class WaitTimeEstimator {

    private static final int MINIMUM_SAMPLES = 3;

    private final QueueTokenRepository tokenRepository;

    public long estimateMinutes(ServiceQueue queue, LocalDate serviceDate, long peopleAhead) {
        List<Long> durations = tokenRepository
                .findTop10ByQueueIdAndServiceDateAndStatusAndCalledAtIsNotNullOrderByServedAtDesc(
                        queue.getId(), serviceDate, TokenStatus.SERVED)
                .stream()
                .map(token -> Duration.between(token.getCalledAt(), token.getServedAt()).toSeconds())
                .filter(seconds -> seconds >= 60 && seconds <= 14400)
                .toList();

        double averageSeconds = queue.getAverageServiceMinutes() * 60.0;

        if (durations.size() >= MINIMUM_SAMPLES) {
            averageSeconds = durations.stream().mapToLong(Long::longValue).average().orElse(averageSeconds);
        }

        return (long) Math.ceil(peopleAhead * averageSeconds / 60.0);
    }
}