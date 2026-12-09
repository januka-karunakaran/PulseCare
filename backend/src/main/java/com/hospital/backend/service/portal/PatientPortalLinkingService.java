package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.PatientPortalAccountLink;
import com.hospital.backend.repository.portal.PatientPortalAccountLinkRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PatientPortalLinkingService {

    private final PatientPortalAccountLinkRepository linkRepository;

    public PatientPortalAccountLink requestLink(String principalId, String patientId, String facilityId) {
        if (principalId == null || principalId.isBlank() || patientId == null || patientId.isBlank()) {
            throw new IllegalArgumentException("principalId and patientId are required");
        }
        linkRepository.findByPatientIdAndFacilityId(patientId, facilityId).ifPresent(existing -> {
            if (!existing.getPrincipalId().equals(principalId)) {
                throw new SecurityException("Patient already linked to another principal");
            }
        });
        PatientPortalAccountLink link = PatientPortalAccountLink.builder()
                .principalId(principalId)
                .patientId(patientId)
                .facilityId(facilityId)
                .verificationStatus("PENDING_VERIFICATION")
                .createdAt(Instant.now())
                .build();
        return linkRepository.save(link);
    }

    public PatientPortalAccountLink verifyLink(String linkId, String staffId, String evidenceRef) {
        if (staffId == null || staffId.isBlank() || evidenceRef == null || evidenceRef.isBlank()) {
            throw new IllegalArgumentException("Staff ID and verification evidence are required");
        }
        PatientPortalAccountLink link = linkRepository.findById(linkId)
                .orElseThrow(() -> new IllegalArgumentException("Portal link not found"));
        link.setVerificationStatus("VERIFIED");
        link.setVerifiedByStaffId(staffId);
        link.setVerificationEvidenceRef(evidenceRef);
        link.setVerifiedAt(Instant.now());
        return linkRepository.save(link);
    }

    public PatientPortalAccountLink requireVerifiedAccess(String principalId, String patientId, String facilityId) {
        PatientPortalAccountLink link = linkRepository.findByPrincipalIdAndFacilityId(principalId, facilityId)
                .orElseThrow(() -> new SecurityException("No portal link for principal"));
        if (!"VERIFIED".equals(link.getVerificationStatus()) || !link.getPatientId().equals(patientId)) {
            throw new SecurityException("Unauthorized or unverified patient portal access");
        }
        return link;
    }
}
