package com.queueless.backend.token;

import com.queueless.backend.audit.AuditService;
import com.queueless.backend.business.BusinessStatus;
import com.queueless.backend.counter.Counter;
import com.queueless.backend.counter.CounterRepository;
import com.queueless.backend.queue.QueueStatus;
import com.queueless.backend.queue.ServiceQueue;
import com.queueless.backend.queue.ServiceQueueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StaffTokenService {

    private final QueueTokenRepository tokenRepository;
    private final ServiceQueueRepository queueRepository;
    private final CounterRepository counterRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final AuditService auditService;

    @Transactional
    public List<StaffTokenResponse> getActiveTokens(UUID businessId, UUID queueId) {
        lockOwnedQueue(businessId, queueId);

        return tokenRepository.findByQueueIdAndServiceDateAndStatusInOrderByTokenNumberAsc(
                        queueId, today(), List.of(TokenStatus.WAITING, TokenStatus.CALLED, TokenStatus.SKIPPED))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public StaffTokenResponse callNext(UUID businessId, UUID queueId, UUID counterId) {
        ServiceQueue queue = lockOwnedQueue(businessId, queueId);

        if (queue.getStatus() == QueueStatus.PAUSED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Queue is paused");
        }

        Counter counter = freeCounter(queueId, counterId);
        QueueToken token = tokenRepository
                .findFirstByCounterIdAndServiceDateAndStatusOrderByTokenNumberAsc(
                        counterId, today(), TokenStatus.WAITING)
                .or(() -> tokenRepository.findFirstByQueueIdAndServiceDateAndStatusOrderByTokenNumberAsc(
                        queueId, today(), TokenStatus.WAITING))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No customers waiting"));

        token.assignCounter(counter);
        token.updateStatus(TokenStatus.CALLED);
        auditService.record(businessId, "TOKEN_CALLED", token.getId());
        eventPublisher.publishEvent(new QueueChangedEvent(queueId));
        return toResponse(token);
    }

    @Transactional
    public StaffTokenResponse serve(UUID businessId, UUID queueId, UUID tokenId) {
        return changeStatus(businessId, queueId, tokenId, TokenStatus.CALLED, TokenStatus.SERVED);
    }

    @Transactional
    public StaffTokenResponse skip(UUID businessId, UUID queueId, UUID tokenId) {
        return changeStatus(businessId, queueId, tokenId, TokenStatus.CALLED, TokenStatus.SKIPPED);
    }

    @Transactional
    public StaffTokenResponse recall(UUID businessId, UUID queueId, UUID counterId, UUID tokenId) {
        lockOwnedQueue(businessId, queueId);
        Counter counter = freeCounter(queueId, counterId);
        StaffTokenResponse response = changeStatus(businessId, queueId, tokenId,
                TokenStatus.SKIPPED, TokenStatus.CALLED);

        tokenRepository.findById(tokenId).ifPresent(token -> token.assignCounter(counter));
        return response;
    }

    @Transactional
    public Map<String, QueueStatus> changeQueueStatus(UUID businessId, UUID queueId, QueueStatus status) {
        ServiceQueue queue = lockOwnedQueue(businessId, queueId);

        queue.updateStatus(status);
        auditService.record(businessId, "QUEUE_" + status, queueId);
        eventPublisher.publishEvent(new QueueChangedEvent(queueId));

        return Map.of("status", queue.getStatus());
    }

    private Counter freeCounter(UUID queueId, UUID counterId) {
        Counter counter = counterRepository.findByIdAndQueueId(counterId, queueId)
                .filter(Counter::isAvailable)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Counter not available"));

        if (tokenRepository.existsByCounterIdAndServiceDateAndStatus(counterId, today(), TokenStatus.CALLED)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Counter already has a called customer");
        }

        return counter;
    }

    private StaffTokenResponse changeStatus(UUID businessId, UUID queueId, UUID tokenId,
                                            TokenStatus expected, TokenStatus next) {
        lockOwnedQueue(businessId, queueId);

        QueueToken token = tokenRepository.findByIdAndQueueIdAndServiceDate(tokenId, queueId, today())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Token not found"));

        if (token.getStatus() != expected) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Token is " + token.getStatus());
        }

        token.updateStatus(next);
        String action = "TOKEN_" + next;

        if (expected == TokenStatus.SKIPPED) {
            action = "TOKEN_RECALLED";
        }

        auditService.record(businessId, action, token.getId());
        eventPublisher.publishEvent(new QueueChangedEvent(queueId));
        return toResponse(token);
    }

    private ServiceQueue lockOwnedQueue(UUID businessId, UUID queueId) {
        ServiceQueue queue = queueRepository.findByIdForUpdate(queueId)
                .filter(found -> found.getBusiness().getId().equals(businessId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Queue not found"));

        if (queue.getBusiness().getStatus() != BusinessStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Business is inactive");
        }

        return queue;
    }

    private LocalDate today() {
        return LocalDate.now(TokenService.ZONE);
    }

    private StaffTokenResponse toResponse(QueueToken token) {
        return new StaffTokenResponse(
                token.getId(), token.getTokenNumber(), token.getCustomerName(), token.getStatus());
    }
}