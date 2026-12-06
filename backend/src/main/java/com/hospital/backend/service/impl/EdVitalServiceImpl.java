package com.hospital.backend.service.impl;

import com.hospital.backend.model.EdVitalObservation;
import com.hospital.backend.repository.EdVitalRepository;
import com.hospital.backend.service.EdVitalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EdVitalServiceImpl implements EdVitalService {

    private final EdVitalRepository repository;

    @Override
    public EdVitalObservation recordManualVital(String visitId, String vitalType, String value, String unit, Instant recordedAt, String actorId) {
        if (value == null || value.isBlank() || unit == null || unit.isBlank()) {
            throw new IllegalArgumentException("Vital value and unit are required");
        }
        return repository.save(EdVitalObservation.builder()
                .visitId(visitId)
                .vitalType(vitalType)
                .value(value)
                .unit(unit)
                .dataSource("MANUAL_NOT_LIVE")
                .recordedAt(recordedAt != null ? recordedAt : Instant.now())
                .enteredAt(Instant.now())
                .enteredBy(actorId)
                .build());
    }

    @Override
    public List<EdVitalObservation> getVitals(String visitId) {
        return repository.findByVisitIdOrderByRecordedAtDesc(visitId);
    }
}
