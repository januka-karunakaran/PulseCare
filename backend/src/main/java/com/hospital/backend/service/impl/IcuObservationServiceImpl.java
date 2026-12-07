package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuObservation;
import com.hospital.backend.repository.IcuObservationRepository;
import com.hospital.backend.service.IcuObservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IcuObservationServiceImpl implements IcuObservationService {

    private final IcuObservationRepository repository;

    @Override
    public IcuObservation recordObservation(String encounterId, String patientId, String metricCode, String value, String unit, Instant collectedAt, String actorId) {
        if (value == null || value.isBlank() || unit == null || unit.isBlank()) {
            throw new IllegalArgumentException("Observation value and unit are required");
        }
        return repository.save(IcuObservation.builder()
                .encounterId(encounterId)
                .patientId(patientId)
                .metricCode(metricCode)
                .value(value)
                .unit(unit)
                .dataSource("MANUAL_NOT_LIVE")
                .collectedAt(collectedAt != null ? collectedAt : Instant.now())
                .enteredAt(Instant.now())
                .enteredBy(actorId)
                .build());
    }

    @Override
    public List<IcuObservation> getFlowsheet(String encounterId) {
        return repository.findByEncounterIdOrderByCollectedAtAsc(encounterId);
    }
}
