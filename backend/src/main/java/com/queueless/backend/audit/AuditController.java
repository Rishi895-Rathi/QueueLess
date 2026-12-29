package com.queueless.backend.audit;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class AuditController {

    private final AuditService auditService;

    @GetMapping("/api/audit-logs")
    public List<AuditLogResponse> getLogs(@AuthenticationPrincipal Jwt jwt) {
        return auditService.getRecent(UUID.fromString(jwt.getClaimAsString("businessId")));
    }
}