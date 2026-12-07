package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodUnit;
import com.hospital.backend.repository.bloodbank.BloodUnitRepository;
import com.hospital.backend.repository.bloodbank.CrossmatchAttestationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BloodIssueReleaseService {
    private final BloodUnitRepository unitRepository;
    private final CrossmatchAttestationRepository crossmatchRepository;

    public BloodUnit issueUnit(String unitBarcode, String patientId, String issuedBy, String receivingClinician) {
        if (issuedBy == null || issuedBy.isBlank() || receivingClinician == null || receivingClinician.isBlank()) {
            throw new IllegalArgumentException("Two-stage attestation (lab issuer + receiving clinician) is required");
        }
        BloodUnit unit = unitRepository.findByUnitBarcode(unitBarcode)
            .orElseThrow(() -> new IllegalArgumentException("Unit not found: " + unitBarcode));
        if (!"RESERVED".equals(unit.getStatus()) || !patientId.equals(unit.getAttachedPatientId())) {
            throw new IllegalStateException("Wrong patient or unit not reserved for patient: " + patientId);
        }
        boolean crossmatchOk = crossmatchRepository
            .findTopByPatientIdAndUnitBarcodeOrderByAttestedAtUtcDesc(patientId, unitBarcode)
            .map(a -> "VERIFIED_HUMAN_ATTESTATION".equals(a.getAttestationStatus()))
            .orElse(false);
        if (!crossmatchOk) {
            throw new IllegalStateException("Verified human crossmatch attestation required before issue");
        }
        unit.setStatus("ISSUED");
        return unitRepository.save(unit);
    }
}
