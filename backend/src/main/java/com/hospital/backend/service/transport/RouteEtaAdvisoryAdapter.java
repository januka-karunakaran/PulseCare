package com.hospital.backend.service.transport;

public interface RouteEtaAdvisoryAdapter {
    String getStatus();
    Integer getEstimatedMinutes(String origin, String destination);
}
