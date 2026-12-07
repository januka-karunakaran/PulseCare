package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodUnit;
import com.hospital.backend.repository.bloodbank.BloodUnitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmergencyReleaseExceptionService {
    private final BloodUnitRepository unitRepository;

    public BloodUnit releaseWithException(
        String unitBarcode,
        String patientId,
        boolean policyApproved,
        String clinicianSignedBy,
        String transfusionOfficerSignedBy,
        String justification
    ) {
        if (!policyApproved ||
            clinicianSignedBy == null || clinicianSignedBy.isBlank() ||
            transfusionOfficerSignedBy == null || transfusionOfficerSignedBy.isBlank() ||
            justification == null || justification.isBlank()) {
            throw new IllegalStateException("Emergency release requires approved policy, dual signatures, and justification");
        }
        BloodUnit unit = unitRepository.findByUnitBarcode(unitBarcode)
            .orElseThrow(() -> new IllegalArgumentException("Unit not found: " + unitBarcode));
        unit.setAttachedPatientId(patientId);
        unit.setStatus("RELEASED_WITH_AUTHORIZED_EXCEPTION");
        return unitRepository.save(unit);
    }
}
