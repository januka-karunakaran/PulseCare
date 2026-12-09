package com.hospital.backend.service.portal;

import com.hospital.backend.model.portal.PortalServiceRequest;
import com.hospital.backend.repository.portal.PortalServiceRequestRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalServiceRequestService {

    private final PatientPortalLinkingService linkingService;
    private final PortalServiceRequestRepository requestRepository;

    public PortalServiceRequest submitRequest(
            String principalId,
            String patientId,
            String facilityId,
            String requestType,
            String details) {
        linkingService.requireVerifiedAccess(principalId, patientId, facilityId);
        PortalServiceRequest request = PortalServiceRequest.builder()
                .patientId(patientId)
                .requestType(requestType)
                .details(details)
                .status("PENDING_HUMAN_APPROVAL")
                .createdAt(Instant.now())
                .build();
        return requestRepository.save(request);
    }
}
