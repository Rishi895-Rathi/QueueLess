package com.queueless.backend.business;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/business")
@RequiredArgsConstructor
public class BusinessController {

    // through here we can update the profile

    private final BusinessService businessService;

    @GetMapping("/me")
    public BusinessResponse getMyBusiness(@AuthenticationPrincipal Jwt jwt) {
        return businessService.getBusiness(businessId(jwt));
    }

    @PutMapping("/me")
    public BusinessResponse updateMyBusiness(@AuthenticationPrincipal Jwt jwt,
                                             @Valid @RequestBody UpdateBusinessRequest request) {
        return businessService.updateBusiness(businessId(jwt), request);
    }

    private UUID businessId(Jwt jwt) {
        return UUID.fromString(jwt.getClaimAsString("businessId"));
    }
}