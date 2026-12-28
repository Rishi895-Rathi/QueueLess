package com.queueless.backend.token;

import com.queueless.backend.queue.QueueStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/queues/{queueId}")
@RequiredArgsConstructor
public class StaffTokenController {

    private final StaffTokenService staffTokenService;

    @GetMapping("/tokens")
    public List<StaffTokenResponse> getActiveTokens(@AuthenticationPrincipal Jwt jwt,
                                                    @PathVariable UUID queueId) {
        return staffTokenService.getActiveTokens(businessId(jwt), queueId);
    }

    @PostMapping("/counters/{counterId}/call-next")
    public StaffTokenResponse callNext(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID queueId,
                                       @PathVariable UUID counterId) {
        return staffTokenService.callNext(businessId(jwt), queueId, counterId);
    }

    @PostMapping("/tokens/{tokenId}/serve")
    public StaffTokenResponse serve(@AuthenticationPrincipal Jwt jwt,
                                    @PathVariable UUID queueId, @PathVariable UUID tokenId) {
        return staffTokenService.serve(businessId(jwt), queueId, tokenId);
    }

    @PostMapping("/tokens/{tokenId}/skip")
    public StaffTokenResponse skip(@AuthenticationPrincipal Jwt jwt,
                                   @PathVariable UUID queueId, @PathVariable UUID tokenId) {
        return staffTokenService.skip(businessId(jwt), queueId, tokenId);
    }

    @PostMapping("/counters/{counterId}/tokens/{tokenId}/recall")
    public StaffTokenResponse recall(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID queueId,
                                     @PathVariable UUID counterId, @PathVariable UUID tokenId) {
        return staffTokenService.recall(businessId(jwt), queueId, counterId, tokenId);
    }

    @PostMapping("/pause")
    public Map<String, QueueStatus> pause(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID queueId) {
        return staffTokenService.changeQueueStatus(businessId(jwt), queueId, QueueStatus.PAUSED);
    }

    @PostMapping("/resume")
    public Map<String, QueueStatus> resume(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID queueId) {
        return staffTokenService.changeQueueStatus(businessId(jwt), queueId, QueueStatus.OPEN);
    }

    @PostMapping("/close")
    public Map<String, QueueStatus> close(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID queueId) {
        return staffTokenService.changeQueueStatus(businessId(jwt), queueId, QueueStatus.CLOSED);
    }

    private UUID businessId(Jwt jwt) {
        return UUID.fromString(jwt.getClaimAsString("businessId"));
    }
}