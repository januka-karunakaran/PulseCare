package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrRecordIndex;
import com.hospital.backend.repository.ehr.EhrRecordIndexRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EhrRecordIndexService {
    private final EhrRecordIndexRepository indexRepository;

    public EhrRecordIndex getOrCreate(String patientId, String facilityId) {
        return indexRepository.findByPatientId(patientId).orElseGet(() -> {
            EhrRecordIndex idx = new EhrRecordIndex();
            idx.setEhrId("EHR-" + patientId);
            idx.setPatientId(patientId);
            idx.setFacilityId(facilityId);
            return indexRepository.save(idx);
        });
    }

    public EhrRecordIndex getScoped(String patientId, String callerPatientId, boolean isStaff) {
        if (!isStaff && !patientId.equals(callerPatientId)) {
            throw new SecurityException("Cross-patient EHR access denied");
        }
        return indexRepository.findByPatientId(patientId)
            .orElseThrow(() -> new IllegalArgumentException("EHR index not found for patient: " + patientId));
    }
}
