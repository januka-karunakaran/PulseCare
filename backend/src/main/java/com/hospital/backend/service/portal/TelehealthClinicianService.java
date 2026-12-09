package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.TelehealthClinicianCredential;
import com.hospital.backend.repository.portal.TelehealthClinicianCredentialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TelehealthClinicianService {

    private final TelehealthClinicianCredentialRepository credentialRepository;

    public void requireVerifiedClinician(String clinicianId) {
        TelehealthClinicianCredential cred = credentialRepository.findByClinicianId(clinicianId)
                .orElseThrow(() -> new SecurityException("Clinician credential not found (NOT_VERIFIED)"));
        if (!"VERIFIED".equals(cred.getVerificationStatus())) {
            throw new SecurityException("Clinician is NOT_VERIFIED for telehealth");
        }
    }
}
