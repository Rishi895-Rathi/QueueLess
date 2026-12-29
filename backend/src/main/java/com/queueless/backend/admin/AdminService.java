package com.queueless.backend.admin;

import com.queueless.backend.audit.AuditService;
import com.queueless.backend.business.Business;
import com.queueless.backend.business.BusinessRepository;
import com.queueless.backend.business.BusinessStatus;
import com.queueless.backend.queue.ServiceQueueRepository;
import com.queueless.backend.token.QueueTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {

    private final BusinessRepository businessRepository;
    private final ServiceQueueRepository queueRepository;
    private final QueueTokenRepository tokenRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public List<BusinessSummaryResponse> getBusinesses() {
        return businessRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public BusinessSummaryResponse changeStatus(UUID businessId, BusinessStatus status) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Business not found"));

        business.updateStatus(status);
        auditService.record(businessId, "BUSINESS_" + status, businessId);
        log.info("Super admin changed business {} status to {}", businessId, status);

        return toResponse(business);
    }

    @Transactional(readOnly = true)
    public PlatformStatsResponse getStats() {
        return new PlatformStatsResponse(
                businessRepository.count(),
                businessRepository.countByStatus(BusinessStatus.ACTIVE),
                queueRepository.count(),
                tokenRepository.count());
    }

    private BusinessSummaryResponse toResponse(Business business) {
        return new BusinessSummaryResponse(
                business.getId(), business.getName(), business.getCategory(),
                business.getPhone(), business.getStatus(), business.getCreatedAt());
    }
}