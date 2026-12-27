package com.queueless.backend.audit;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(UUID businessId, String action, UUID entityId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UUID actorId = null;

        if (authentication instanceof JwtAuthenticationToken jwt) {
            actorId = UUID.fromString(jwt.getToken().getSubject());
        }

        auditLogRepository.save(new AuditLog(businessId, actorId, action, entityId));
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> getRecent(UUID businessId) {
        return auditLogRepository.findRecent(businessId, PageRequest.of(0, 100));
    }
}