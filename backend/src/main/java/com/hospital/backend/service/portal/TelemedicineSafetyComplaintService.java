package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.TelemedicineSafetyComplaint;
import com.hospital.backend.repository.portal.TelemedicineSafetyComplaintRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TelemedicineSafetyComplaintService {

    private final PatientPortalLinkingService linkingService;
    private final TelemedicineSafetyComplaintRepository complaintRepository;

    public TelemedicineSafetyComplaint submitComplaint(
            String principalId,
            String patientId,
            String facilityId,
            String appointmentId,
            String category,
            String description) {
        linkingService.requireVerifiedAccess(principalId, patientId, facilityId);
        TelemedicineSafetyComplaint complaint = TelemedicineSafetyComplaint.builder()
                .patientId(patientId)
                .appointmentId(appointmentId)
                .category(category)
                .description(description)
                .status("OPEN_FOR_STAFF_REVIEW")
                .createdAt(Instant.now())
                .build();
        return complaintRepository.save(complaint);
    }
}
