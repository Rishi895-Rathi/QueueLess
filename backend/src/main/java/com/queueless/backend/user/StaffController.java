package com.queueless.backend.user;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StaffResponse createStaff(@AuthenticationPrincipal Jwt jwt,
                                     @Valid @RequestBody CreateStaffRequest request) {
        return staffService.createStaff(businessId(jwt), request);
    }

    @GetMapping
    public List<StaffResponse> getStaff(@AuthenticationPrincipal Jwt jwt) {
        return staffService.getStaff(businessId(jwt));
    }

    @PostMapping("/{staffId}/deactivate")
    public StaffResponse deactivate(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID staffId) {
        return staffService.changeActive(businessId(jwt), staffId, false);
    }

    @PostMapping("/{staffId}/activate")
    public StaffResponse activate(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID staffId) {
        return staffService.changeActive(businessId(jwt), staffId, true);
    }

    private UUID businessId(Jwt jwt) {
        return UUID.fromString(jwt.getClaimAsString("businessId"));
    }
}