package com.queueless.backend.token;

import com.queueless.backend.counter.Counter;
import com.queueless.backend.counter.CounterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
public class CounterBalancer {

    private final QueueTokenRepository tokenRepository;
    private final CounterRepository counterRepository;

    public void assign(QueueToken token) {
        available(token.getQueue().getId()).stream()
                .min(Comparator.comparingLong((Counter counter) -> tokenRepository
                        .countByCounterIdAndServiceDateAndStatus(
                                counter.getId(), token.getServiceDate(), TokenStatus.WAITING)))
                .ifPresent(token::assignCounter);
    }

    public void rebalance(UUID queueId) {
        List<Counter> counters = available(queueId);

        if (counters.isEmpty()) {
            return;
        }

        List<QueueToken> waiting = tokenRepository.findByQueueIdAndServiceDateAndStatusInOrderByTokenNumberAsc(
                queueId, LocalDate.now(TokenService.ZONE), List.of(TokenStatus.WAITING));

        for (int i = 0; i < waiting.size(); i++) {
            waiting.get(i).assignCounter(counters.get(i % counters.size()));
        }
    }

    private List<Counter> available(UUID queueId) {
        return counterRepository.findByQueueIdOrderByNameAsc(queueId)
                .stream()
                .filter(Counter::isAvailable)
                .toList();
    }
}