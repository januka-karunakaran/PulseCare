package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransitMedicationRecord;
import com.hospital.backend.repository.transport.TransitMedicationRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransitMedicationService {
    private final TransitMedicationRecordRepository repository;

    public TransitMedicationRecord recordAdministration(TransitMedicationRecord record) {
        if (record.getOrderRef() == null || record.getOrderRef().isBlank() ||
            record.getAdministeredBy() == null || record.getAdministeredBy().isBlank()) {
            throw new IllegalStateException("Valid clinical order reference and clinician signature required");
        }
        return repository.save(record);
    }
}
