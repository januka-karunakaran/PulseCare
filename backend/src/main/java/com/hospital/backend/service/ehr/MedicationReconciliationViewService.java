package com.hospital.backend.service.ehr;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MedicationReconciliationViewService {

    public List<String> findDiscrepanciesForClinicianReview(List<String> prescribed, List<String> patientReported) {
        return patientReported.stream()
            .filter(med -> !prescribed.contains(med))
            .toList();
    }
}
