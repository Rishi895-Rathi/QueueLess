package com.queueless.backend.counter;

import com.queueless.backend.queue.ServiceQueue;
import com.queueless.backend.queue.ServiceQueueRepository;
import com.queueless.backend.token.CounterBalancer;
import com.queueless.backend.token.QueueChangedEvent;
import com.queueless.backend.token.QueueTokenRepository;
import com.queueless.backend.token.TokenStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/queues/{queueId}/counters")
@RequiredArgsConstructor
public class CounterController {

    private final CounterRepository counterRepository;
    private final ServiceQueueRepository queueRepository;
    private final QueueTokenRepository tokenRepository;
    private final CounterBalancer counterBalancer;
    private final ApplicationEventPublisher eventPublisher;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public CounterResponse create(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID queueId,
                                  @Valid @RequestBody CreateCounterRequest request) {
        ServiceQueue queue = ownedQueue(jwt, queueId);
        queueRepository.findByIdForUpdate(queueId);
        Counter counter = counterRepository.save(new Counter(queue, request.name().trim()));
        refresh(queueId);
        return toResponse(counter);
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<CounterResponse> list(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID queueId) {
        ownedQueue(jwt, queueId);
        return counterRepository.findByQueueIdOrderByNameAsc(queueId).stream().map(this::toResponse).toList();
    }

    @PostMapping("/{counterId}/{action:activate|deactivate|pause|resume}")
    @Transactional
    public CounterResponse change(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID queueId,
                                  @PathVariable UUID counterId, @PathVariable String action) {
        ownedQueue(jwt, queueId);
        queueRepository.findByIdForUpdate(queueId);

        Counter counter = counterRepository.findByIdAndQueueId(counterId, queueId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Counter not found"));

        if (action.equals("deactivate") && tokenRepository.existsByCounterIdAndServiceDateAndStatus(
                counterId, LocalDate.now(ZoneId.of("Asia/Kolkata")), TokenStatus.CALLED)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Serve or skip the called customer first");
        }

        switch (action) {
            case "activate" -> counter.updateActive(true);
            case "deactivate" -> counter.updateActive(false);
            case "pause" -> counter.updatePaused(true);
            default -> counter.updatePaused(false);
        }

        refresh(queueId);
        return toResponse(counter);
    }

    private void refresh(UUID queueId) {
        counterBalancer.rebalance(queueId);
        eventPublisher.publishEvent(new QueueChangedEvent(queueId));
    }

    private ServiceQueue ownedQueue(Jwt jwt, UUID queueId) {
        UUID businessId = UUID.fromString(jwt.getClaimAsString("businessId"));
        return queueRepository.findById(queueId)
                .filter(queue -> queue.getBusiness().getId().equals(businessId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Queue not found"));
    }

    private CounterResponse toResponse(Counter counter) {
        return new CounterResponse(counter.getId(), counter.getName(), counter.isActive(), counter.isPaused());
    }
}