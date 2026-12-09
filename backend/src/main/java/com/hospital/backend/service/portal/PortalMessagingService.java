package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.PortalMessageThread;
import com.hospital.backend.repository.portal.PortalMessageThreadRepository;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalMessagingService {

    private final PatientPortalLinkingService linkingService;
    private final PortalMessageThreadRepository threadRepository;

    public PortalMessageThread createThread(
            String principalId,
            String patientId,
            String facilityId,
            String department,
            String subject) {
        linkingService.requireVerifiedAccess(principalId, patientId, facilityId);
        PortalMessageThread thread = PortalMessageThread.builder()
                .patientId(patientId)
                .facilityId(facilityId)
                .department(department)
                .subject(subject)
                .status("OPEN")
                .createdAt(Instant.now())
                .build();
        return threadRepository.save(thread);
    }

    public List<PortalMessageThread> listThreads(String principalId, String patientId, String facilityId) {
        linkingService.requireVerifiedAccess(principalId, patientId, facilityId);
        return threadRepository.findByPatientIdAndFacilityId(patientId, facilityId);
    }
}
