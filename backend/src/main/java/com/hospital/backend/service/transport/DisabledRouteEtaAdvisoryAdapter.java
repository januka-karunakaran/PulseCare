package com.hospital.backend.service.transport;

import org.springframework.stereotype.Service;

@Service
public class DisabledRouteEtaAdvisoryAdapter implements RouteEtaAdvisoryAdapter {
    @Override
    public String getStatus() {
        return "UNAVAILABLE_NOT_CONFIGURED";
    }

    @Override
    public Integer getEstimatedMinutes(String origin, String destination) {
        return null;
    }
}
