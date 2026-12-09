package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.PortalPrevisitIntake;
import com.hospital.backend.repository.portal.PortalPrevisitIntakeRepository;
import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalPrevisitIntakeService {

    private final PatientPortalLinkingService linkingService;
    private final PortalPrevisitIntakeRepository intakeRepository;

    public PortalPrevisitIntake submitIntake(
            String principalId,
            String patientId,
            String facilityId,
            String appointmentId,
            String questionnaireVersion,
            Map<String, String> responses) {
        linkingService.requireVerifiedAccess(principalId, patientId, facilityId);
        if (responses == null || responses.isEmpty()) {
            throw new IllegalArgumentException("Intake responses cannot be empty");
        }
        PortalPrevisitIntake intake = PortalPrevisitIntake.builder()
                .patientId(patientId)
                .appointmentId(appointmentId)
                .questionnaireVersion(questionnaireVersion)
                .responses(responses)
                .provenance("PATIENT_REPORTED_UNVERIFIED")
                .reviewStatus("PENDING_STAFF_REVIEW")
                .submittedAt(Instant.now())
                .build();
        return intakeRepository.save(intake);
    }
}
