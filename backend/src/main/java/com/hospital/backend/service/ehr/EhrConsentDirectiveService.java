package com.hospital.backend.service.ehr;

import com.hospital.backend.repository.ehr.EhrConsentDirectiveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EhrConsentDirectiveService {
    private final EhrConsentDirectiveRepository consentRepository;

    public boolean isSharingPermitted(String patientId) {
        return consentRepository
            .findTopByPatientIdAndPurposeOrderByUpdatedAtUtcDesc(patientId, "SHARING")
            .map(d -> "ACTIVE".equals(d.getStatus()))
            .orElse(false);
    }
}
