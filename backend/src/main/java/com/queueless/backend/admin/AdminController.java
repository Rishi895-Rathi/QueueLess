package com.queueless.backend.admin;

import com.queueless.backend.business.BusinessStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

// Is poore controller ka access SecurityConfig mein sirf SUPER_ADMIN ko hai
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/businesses")
    public List<BusinessSummaryResponse> getBusinesses() {
        return adminService.getBusinesses();
    }

    @PostMapping("/businesses/{businessId}/activate")
    public BusinessSummaryResponse activate(@PathVariable UUID businessId) {
        return adminService.changeStatus(businessId, BusinessStatus.ACTIVE);
    }

    @PostMapping("/businesses/{businessId}/deactivate")
    public BusinessSummaryResponse deactivate(@PathVariable UUID businessId) {
        return adminService.changeStatus(businessId, BusinessStatus.INACTIVE);
    }

    @GetMapping("/stats")
    public PlatformStatsResponse getStats() {
        return adminService.getStats();
    }
}