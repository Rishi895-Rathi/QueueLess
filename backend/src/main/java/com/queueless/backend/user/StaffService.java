package com.queueless.backend.user;

import com.queueless.backend.audit.AuditService;
import com.queueless.backend.business.Business;
import com.queueless.backend.business.BusinessRepository;
import com.queueless.backend.business.BusinessStatus;
import com.queueless.backend.common.EmailAlreadyUsedException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StaffService {

    private final UserRepository userRepository;
    private final BusinessRepository businessRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    @Transactional
    public StaffResponse createStaff(UUID businessId, CreateStaffRequest request) {
        Business business = findActiveBusiness(businessId);
        String email = request.email().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }

        User staff = userRepository.save(new User(
                business, request.fullName().trim(), email,
                passwordEncoder.encode(request.password()), Role.STAFF
        ));

        return toResponse(staff);
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> getStaff(UUID businessId) {
        findActiveBusiness(businessId);

        return userRepository.findByBusinessIdAndRoleOrderByFullNameAsc(businessId, Role.STAFF)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public StaffResponse changeActive(UUID businessId, UUID staffId, boolean active) {
        findActiveBusiness(businessId);

        User staff = userRepository.findByIdAndBusinessIdAndRole(staffId, businessId, Role.STAFF)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Staff not found"));

        staff.updateActive(active);
        String action = "STAFF_DEACTIVATED";

        if (active) {
            action = "STAFF_ACTIVATED";
        }

        auditService.record(businessId, action, staff.getId());
        return toResponse(staff);
    }

    private Business findActiveBusiness(UUID businessId) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Business not found"));

        if (business.getStatus() == BusinessStatus.INACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Business is inactive");
        }

        return business;
    }

    private StaffResponse toResponse(User user) {
        return new StaffResponse(
                user.getId(), user.getFullName(), user.getEmail(), user.getRole(), user.isActive());
    }
}