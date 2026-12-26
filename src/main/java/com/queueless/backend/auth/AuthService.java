package com.queueless.backend.auth;

import com.queueless.backend.business.Business;
import com.queueless.backend.business.BusinessRepository;
import com.queueless.backend.business.BusinessStatus;
import com.queueless.backend.common.EmailAlreadyUsedException;
import com.queueless.backend.common.InvalidCredentialsException;
import com.queueless.backend.user.Role;
import com.queueless.backend.user.User;
import com.queueless.backend.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final BusinessRepository businessRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public RegisterBusinessResponse registerBusiness(RegisterBusinessRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }

        Business business = businessRepository.save(
                new Business(request.businessName(), request.category(), request.phone())
        );

        String passwordHash = passwordEncoder.encode(request.password());

        User user = userRepository.save(
                new User(business, request.fullName(), email, passwordHash, Role.BUSINESS_ADMIN)
        );

        return new RegisterBusinessResponse(business.getId(), user.getId());
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String email = request.email().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        if (!user.isActive()) {
            throw new InvalidCredentialsException();
        }

        if (user.getBusiness() != null && user.getBusiness().getStatus() == BusinessStatus.INACTIVE) {
            throw new InvalidCredentialsException();
        }

        return jwtService.createToken(user);
    }
}