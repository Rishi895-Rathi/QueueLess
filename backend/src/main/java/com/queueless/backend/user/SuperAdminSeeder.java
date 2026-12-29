package com.queueless.backend.user;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

// App start hote hi Super Admin banata hai, taaki koi public API se ye account na bana sake
@Component
public class SuperAdminSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public SuperAdminSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder,
                            @Value("${app.super-admin.email}") String email,
                            @Value("${app.super-admin.password}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email.trim().toLowerCase(Locale.ROOT);
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        // Config nahi di ya account pehle se hai to kuch nahi karna
        if (email.isBlank() || userRepository.existsByEmail(email)) {
            return;
        }

        if (password.length() < 12) {
            throw new IllegalStateException("Super admin password must be at least 12 characters");
        }

        // Super Admin kisi business ka nahi hota, isliye business null
        userRepository.save(new User(
                null, "Super Admin", email, passwordEncoder.encode(password), Role.SUPER_ADMIN));
    }
}