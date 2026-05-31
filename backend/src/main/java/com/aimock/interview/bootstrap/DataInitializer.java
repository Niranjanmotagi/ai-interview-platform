package com.aimock.interview.bootstrap;

import com.aimock.interview.user.domain.Role;
import com.aimock.interview.user.domain.User;
import com.aimock.interview.user.repository.RoleRepository;
import com.aimock.interview.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Seeds the two required roles and a bootstrap administrator on startup.
 * Idempotent: safe to run on every boot.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Role userRole = ensureRole(Role.USER, "Standard candidate user");
        Role adminRole = ensureRole(Role.ADMIN, "Platform administrator");

        if (!userRepository.existsByEmailIgnoreCase(adminEmail)) {
            User admin = User.builder()
                    .fullName("Platform Admin")
                    .email(adminEmail.toLowerCase())
                    .passwordHash(passwordEncoder.encode(adminPassword))
                    .enabled(true)
                    .accountNonLocked(true)
                    .build();
            admin.addRole(userRole);
            admin.addRole(adminRole);
            userRepository.save(admin);
            log.info("Seeded bootstrap admin account: {}", adminEmail);
        }
    }

    private Role ensureRole(String name, String description) {
        return roleRepository.findByName(name)
                .orElseGet(() -> roleRepository.save(
                        Role.builder().name(name).description(description).build()));
    }
}
