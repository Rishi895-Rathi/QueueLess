package com.queueless.backend.business;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/business")
@RequiredArgsConstructor
public class BusinessController {

    private final BusinessService businessService;

    @GetMapping("/me")
    public BusinessResponse getMyBusiness(@AuthenticationPrincipal Jwt jwt) {
        UUID businessId = UUID.fromString(jwt.getClaimAsString("businessId"));
        return businessService.getBusiness(businessId);
    }
}