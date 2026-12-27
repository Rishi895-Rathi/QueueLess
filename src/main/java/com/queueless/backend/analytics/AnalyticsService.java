package com.queueless.backend.analytics;

import com.queueless.backend.token.QueueToken;
import com.queueless.backend.token.TokenStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    private final AnalyticsRepository analyticsRepository;

    @Transactional(readOnly = true)
    public AnalyticsResponse getReport(UUID businessId, int days) {
        if (days < 1 || days > 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "days must be between 1 and 30");
        }

        LocalDate fromDate = LocalDate.now(ZONE).minusDays(days - 1L);
        List<QueueToken> tokens = analyticsRepository.findSince(businessId, fromDate);

        double averageWait = tokens.stream()
                .filter(token -> token.getCalledAt() != null)
                .mapToLong(token -> Duration.between(token.getCreatedAt(), token.getCalledAt()).toSeconds())
                .average()
                .orElse(0) / 60.0;

        double averageService = tokens.stream()
                .filter(token -> token.getCalledAt() != null && token.getServedAt() != null)
                .mapToLong(token -> Duration.between(token.getCalledAt(), token.getServedAt()).toSeconds())
                .average()
                .orElse(0) / 60.0;

        Map<Integer, Long> byHour = tokens.stream()
                .collect(Collectors.groupingBy(
                        token -> token.getCreatedAt().atZone(ZONE).getHour(),
                        TreeMap::new,
                        Collectors.counting()));

        Map<LocalDate, Long> byDay = tokens.stream()
                .collect(Collectors.groupingBy(QueueToken::getServiceDate, TreeMap::new, Collectors.counting()));

        return new AnalyticsResponse(
                fromDate,
                tokens.size(),
                countByStatus(tokens, TokenStatus.SERVED),
                countByStatus(tokens, TokenStatus.CANCELLED),
                countByStatus(tokens, TokenStatus.SKIPPED),
                round(averageWait),
                round(averageService),
                byHour,
                byDay);
    }

    private long countByStatus(List<QueueToken> tokens, TokenStatus status) {
        return tokens.stream()
                .filter(token -> token.getStatus() == status)
                .count();
    }

    private double round(double value) {
        return Math.round(value * 10) / 10.0;
    }
}