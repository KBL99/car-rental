package com.carrental.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminAuthService {

    private final String configuredUsername;
    private final String configuredPasswordHash;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AdminAuthService(@Value("${admin.username:}") String configuredUsername,
                            @Value("${admin.password-hash:}") String configuredPasswordHash) {
        this.configuredUsername = configuredUsername;
        this.configuredPasswordHash = configuredPasswordHash;
    }

    public boolean isConfigured() {
        return isPresent(configuredUsername) && isPresent(configuredPasswordHash);
    }

    public boolean authenticate(String username, String password) {
        if (!isConfigured()) {
            return false;
        }
        if (!configuredUsername.equals(username)) {
            return false;
        }
        return passwordEncoder.matches(password, configuredPasswordHash);
    }

    private boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }
}