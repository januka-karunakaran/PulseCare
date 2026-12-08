package com.hospital.backend.service.transport;

import org.springframework.stereotype.Service;

@Service
public class TransportApprovalService {

    public void validateApproval(
        String clinicianSignedBy,
        String policyVersion,
        String consentRef,
        String incapacityExceptionApprovedBy
    ) {
        if (clinicianSignedBy == null || clinicianSignedBy.isBlank() ||
            policyVersion == null || policyVersion.isBlank()) {
            throw new IllegalStateException("Clinician signature and approved policy version are required");
        }
        boolean hasConsent = consentRef != null && !consentRef.isBlank();
        boolean hasException = incapacityExceptionApprovedBy != null && !incapacityExceptionApprovedBy.isBlank();
        if (!hasConsent && !hasException) {
            throw new IllegalStateException("Patient consent reference or authorized incapacity exception required");
        }
    }
}
