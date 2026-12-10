package com.hospital.backend.service.readiness;

import org.springframework.stereotype.Service;

@Service
public class ProductionConfigValidator {

    public void validateProductionEnvironment(String profile, String jwtSecret, String mongoUri) {
        if (!"prod".equalsIgnoreCase(profile)) {
            return;
        }
        if (jwtSecret == null || jwtSecret.length() < 32 || jwtSecret.contains("changeme") || jwtSecret.contains("ci-only")) {
            throw new IllegalStateException("Insecure or missing JWT_SECRET for production profile");
        }
        if (mongoUri == null || mongoUri.isBlank() || mongoUri.contains("localhost")) {
            throw new IllegalStateException("Invalid MONGODB_URI for production profile");
        }
    }
}
