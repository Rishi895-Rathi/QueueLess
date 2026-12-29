package com.queueless.backend.analytics;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/api/analytics")
    public AnalyticsResponse getReport(@AuthenticationPrincipal Jwt jwt,
                                       @RequestParam(defaultValue = "1") int days) {
        UUID businessId = UUID.fromString(jwt.getClaimAsString("businessId"));
        return analyticsService.getReport(businessId, days);
    }
}