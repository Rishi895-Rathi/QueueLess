package com.queueless.backend.notification;

import com.queueless.backend.audit.AuditService;
import com.queueless.backend.queue.ServiceQueueRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class DelayController {

    private final ServiceQueueRepository queueRepository;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;

    @PostMapping("/api/queues/{queueId}/delay")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Transactional
    public void announceDelay(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID queueId,
                              @Valid @RequestBody DelayRequest request) {
        UUID businessId = UUID.fromString(jwt.getClaimAsString("businessId"));

        // Sirf apne business ki queue par delay bhej sakte hain
        queueRepository.findById(queueId)
                .filter(queue -> queue.getBusiness().getId().equals(businessId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Queue not found"));

        auditService.record(businessId, "QUEUE_DELAYED", queueId);
        eventPublisher.publishEvent(new QueueDelayedEvent(queueId, request.minutes()));
    }
}