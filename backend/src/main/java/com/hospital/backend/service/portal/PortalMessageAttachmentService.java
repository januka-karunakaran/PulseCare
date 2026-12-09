package com.hospital.backend.service.portal;

import com.hospital.backend.service.ehr.EhrBinaryStorageAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalMessageAttachmentService {

    private final PatientPortalLinkingService linkingService;
    private final EhrBinaryStorageAdapter binaryStorageAdapter;

    public void attachFile(
            String principalId,
            String patientId,
            String facilityId,
            String threadId,
            String objectKey,
            byte[] content) {
        linkingService.requireVerifiedAccess(principalId, patientId, facilityId);
        if ("NOT_CONFIGURED".equals(binaryStorageAdapter.getStorageStatus())) {
            throw new IllegalStateException("Message attachment storage/scanner is NOT_CONFIGURED");
        }
        binaryStorageAdapter.storePrivate(objectKey, content);
    }
}
