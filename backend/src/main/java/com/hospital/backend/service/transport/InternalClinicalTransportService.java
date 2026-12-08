package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportRequest;
import com.hospital.backend.repository.transport.TransportRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class InternalClinicalTransportService {
    private static final Set<String> UNITS = Set.of("ICU", "OR", "PACU", "ED");
    private final TransportRequestRepository requestRepository;

    public TransportRequest requestInternalHandoff(TransportRequest req, String unitType, String authorizedBy) {
        if (!UNITS.contains(unitType) || authorizedBy == null || authorizedBy.isBlank()) {
            throw new IllegalStateException("Valid clinical unit and authorization required for internal handoff");
        }
        req.setCategory("INTERNAL");
        return requestRepository.save(req);
    }
}
