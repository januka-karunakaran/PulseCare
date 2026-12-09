package com.hospital.backend.service.portal;

public interface TelehealthMediaProviderAdapter {
    String getProviderStatus();
    String createJoinGrant(String appointmentId, String actorId, String role);
}
