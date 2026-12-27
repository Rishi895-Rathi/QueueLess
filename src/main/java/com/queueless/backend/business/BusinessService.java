package com.queueless.backend.business;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

// logic to setup the opening and closing time

@Service
@RequiredArgsConstructor
public class BusinessService {

    private final BusinessRepository businessRepository;

    @Transactional(readOnly = true)
    public BusinessResponse getBusiness(UUID businessId) {
        return toResponse(findActiveBusiness(businessId));
    }

    @Transactional
    public BusinessResponse updateBusiness(UUID businessId, UpdateBusinessRequest request) {
        if ((request.openingTime() == null) != (request.closingTime() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Give both opening and closing time");
        }

        if (request.openingTime() != null && !request.closingTime().isAfter(request.openingTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Closing time must be after opening time");
        }

        Business business = findActiveBusiness(businessId);
        business.updateProfile(request.name().trim(), request.phone(), request.openingTime(),
                request.closingTime(), request.weeklyOff());

        return toResponse(business);
    }

    private Business findActiveBusiness(UUID businessId) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Business not found"));

        if (business.getStatus() == BusinessStatus.INACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Business is inactive");
        }

        return business;
    }

    private BusinessResponse toResponse(Business business) {
        return new BusinessResponse(business.getId(), business.getName(), business.getCategory(),
                business.getPhone(), business.getStatus(), business.getOpeningTime(),
                business.getClosingTime(), business.getWeeklyOff());
    }
}