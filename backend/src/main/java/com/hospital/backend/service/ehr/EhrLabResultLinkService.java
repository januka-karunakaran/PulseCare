package com.hospital.backend.service.ehr;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EhrLabResultLinkService {

    public List<String> filterReleasedForPatient(String patientId, String callerPatientId, boolean isStaff, List<String> statuses) {
        if (!isStaff && !patientId.equals(callerPatientId)) {
            throw new SecurityException("Cross-patient lab result access denied");
        }
        return statuses.stream()
            .filter(s -> isStaff || "RELEASED".equals(s))
            .toList();
    }
}
