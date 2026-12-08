package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrAllergyRecord;
import com.hospital.backend.repository.ehr.EhrAllergyRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EhrAllergyService {
    private final EhrAllergyRecordRepository repository;

    public EhrAllergyRecord recordAllergy(EhrAllergyRecord record) {
        if (record.getCertaintyStatus() == null || record.getCertaintyStatus().isBlank()) {
            record.setCertaintyStatus("UNKNOWN");
        }
        return repository.save(record);
    }
}
