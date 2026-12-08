package com.hospital.backend.service.ehr;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EhrDisclosureApprovalService {
    private final EhrConsentDirectiveService consentService;

    public void approveDisclosure(String patientId, String requesterId, String approverId) {
        if (!consentService.isSharingPermitted(patientId)) {
            throw new SecurityException("Patient sharing consent not active");
        }
        if (approverId == null || approverId.isBlank() || approverId.equals(requesterId)) {
            throw new SecurityException("Maker-checker approval required for EHR disclosure");
        }
    }
}
