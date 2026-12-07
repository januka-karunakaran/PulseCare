package com.hospital.backend.service.impl;

import com.hospital.backend.model.EdAmbulanceHandoff;
import com.hospital.backend.repository.EdAmbulanceHandoffRepository;
import com.hospital.backend.service.EdAmbulanceHandoffService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EdAmbulanceHandoffServiceImpl implements EdAmbulanceHandoffService {

    private final EdAmbulanceHandoffRepository repository;

    @Override
    public EdAmbulanceHandoff recordManualHandoff(String visitId, String sbarSummary, String sendingCrew, String receivingClinicianId) {
        var existing = repository.findByVisitId(visitId);
        if (existing.isPresent()) {
            return existing.get();
        }
        return repository.save(EdAmbulanceHandoff.builder()
                .visitId(visitId)
                .sbarSummary(sbarSummary)
                .dataSource("MANUAL_EXTERNAL_DISPATCH_NOT_CONNECTED")
                .sendingCrew(sendingCrew)
                .receivingClinicianId(receivingClinicianId)
                .accepted(true)
                .acceptedAt(Instant.now())
                .build());
    }
}
