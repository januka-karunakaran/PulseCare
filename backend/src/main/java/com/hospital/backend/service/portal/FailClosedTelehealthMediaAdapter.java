package com.hospital.backend.service.portal;

import org.springframework.stereotype.Service;

@Service
public class FailClosedTelehealthMediaAdapter implements TelehealthMediaProviderAdapter {

    @Override
    public String getProviderStatus() {
        return "NOT_CONFIGURED";
    }

    @Override
    public String createJoinGrant(String appointmentId, String actorId, String role) {
        throw new IllegalStateException("Telehealth video provider is NOT_CONFIGURED");
    }
}
