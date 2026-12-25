package com.queueless.backend.token;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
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

    @PostMapping("/call-next")
    public StaffTokenResponse callNext(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID queueId) {
        return staffTokenService.callNext(businessId(jwt), queueId);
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

    @PostMapping("/tokens/{tokenId}/recall")
    public StaffTokenResponse recall(@AuthenticationPrincipal Jwt jwt,
                                     @PathVariable UUID queueId, @PathVariable UUID tokenId) {
        return staffTokenService.recall(businessId(jwt), queueId, tokenId);
    }

    private UUID businessId(Jwt jwt) {
        return UUID.fromString(jwt.getClaimAsString("businessId"));
    }
}