package com.hospital.backend.service.hr;

import com.hospital.backend.service.ehr.EhrBinaryStorageAdapter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmployeeDocumentService {

    private final EhrBinaryStorageAdapter binaryStorageAdapter;

    public String getStorageStatus() {
        return binaryStorageAdapter.getStorageStatus();
    }

    public void storeConfidentialDocument(String employeeId, String objectKey, byte[] content) {
        if ("NOT_CONFIGURED".equals(binaryStorageAdapter.getStorageStatus())) {
            throw new IllegalStateException("HR confidential document storage is NOT_CONFIGURED");
        }
        binaryStorageAdapter.storePrivate(objectKey, content);
    }
}
