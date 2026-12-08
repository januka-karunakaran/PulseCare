package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrPatientHistory;
import com.hospital.backend.repository.ehr.EhrPatientHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EhrPatientHistoryService {
    private final EhrPatientHistoryRepository repository;

    public List<EhrPatientHistory> getVisibleHistory(String patientId, boolean hasConfidentialAccess) {
        return repository.findByPatientId(patientId).stream()
            .filter(h -> hasConfidentialAccess || !"RESTRICTED".equals(h.getSensitivityLevel()))
            .toList();
    }
}
