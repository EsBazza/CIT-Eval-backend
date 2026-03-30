package com.alonzo.citeval;

import org.springframework.stereotype.Service;

@Service
public class AdminAuthService {

    // This is your permanent "Master Key" for development
    private static final String MASTER_TOKEN = "CIT-EVAL-ADMIN-SECRET-2024";

    public String authenticate(String user, String pass) {
        // Simple check against your properties/hardcoded credentials
        if ("admin".equals(user) && "root".equals(pass)) {
            return MASTER_TOKEN;
        }
        return null;
    }

    public boolean isValidSession(String token) {
        // If the token matches our Master Key, it's ALWAYS valid.
        // No database check needed, no expiration.
        return MASTER_TOKEN.equals(token);
    }
}