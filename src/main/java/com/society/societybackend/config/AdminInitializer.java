package com.society.societybackend.config;

import com.society.societybackend.user.entity.Role;
import com.society.societybackend.user.entity.User;
import com.society.societybackend.user.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminInitializer {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.phone:}")
    private String adminPhone;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @PostConstruct
    public void init() {

        if (adminPhone.isBlank() || adminPassword.isBlank()) {
            log.warn("app.admin.phone / app.admin.password not set — skipping bootstrap admin creation. " +
                    "Set both to create the initial admin account.");
            return;
        }

        if (userRepository.findByPhone(adminPhone).isPresent()) {
            return;
        }

        User admin = User.builder()
                .name("System Admin")
                .phone(adminPhone)
                .password(passwordEncoder.encode(adminPassword))
                .role(Role.ADMIN)
                .active(true)
                .build();

        userRepository.save(admin);

        log.info("Bootstrap admin account created for phone {}. " +
                "Log in and rotate this password immediately.", adminPhone);
    }
}