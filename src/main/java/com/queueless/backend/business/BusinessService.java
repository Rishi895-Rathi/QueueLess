package com.queueless.backend.business;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BusinessService {

    private final BusinessRepository businessRepository;

    @Transactional(readOnly = true)
    public BusinessResponse getBusiness(UUID businessId) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Business not found"));

        if (business.getStatus() == BusinessStatus.INACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Business is inactive");
        }

        return new BusinessResponse(
                business.getId(),
                business.getName(),
                business.getCategory(),
                business.getPhone(),
                business.getStatus()
        );
    }
}