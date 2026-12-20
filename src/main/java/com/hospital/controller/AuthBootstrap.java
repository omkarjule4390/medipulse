package com.hospital.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AuthBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AuthBootstrap.class);

    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;

    @Value("${ADMIN_EMAIL:}")
    private String adminEmail;
    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;
    @Value("${ADMIN_NAME:Administrator}")
    private String adminName;

    public AuthBootstrap(JdbcTemplate jdbc, PasswordEncoder encoder) {
        this.jdbc = jdbc;
        this.encoder = encoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        jdbc.execute("CREATE TABLE IF NOT EXISTS app_users ("
                + "id BIGSERIAL PRIMARY KEY, "
                + "email VARCHAR(255) NOT NULL UNIQUE, "
                + "password_hash VARCHAR(100) NOT NULL, "
                + "full_name VARCHAR(120) NOT NULL, "
                + "role VARCHAR(30) NOT NULL DEFAULT 'ADMIN', "
                + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)");

        if (adminEmail.isBlank() || adminPassword.isBlank()) {
            log.warn("ADMIN_EMAIL / ADMIN_PASSWORD not set: admin user not created or updated.");
            return;
        }
        if (adminPassword.length() < 8) {
            log.warn("ADMIN_PASSWORD must be at least 8 characters: admin user not created or updated.");
            return;
        }
        String email = adminEmail.trim().toLowerCase();
        List<String> hashes = jdbc.queryForList(
                "SELECT password_hash FROM app_users WHERE email = ?", String.class, email);
        if (hashes.isEmpty()) {
            jdbc.update("INSERT INTO app_users (email, password_hash, full_name, role) VALUES (?, ?, ?, 'ADMIN')",
                    email, encoder.encode(adminPassword), adminName);
            log.info("Admin user created.");
        } else if (!encoder.matches(adminPassword, hashes.get(0))) {
            jdbc.update("UPDATE app_users SET password_hash = ? WHERE email = ?",
                    encoder.encode(adminPassword), email);
            log.info("Admin password updated from ADMIN_PASSWORD.");
        }
    }
}
