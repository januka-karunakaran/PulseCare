package com.hospital.backend.service.ehr;

import org.springframework.stereotype.Service;

@Service
public class FailClosedBinaryStorageAdapter implements EhrBinaryStorageAdapter {
    @Override
    public String getStorageStatus() {
        return "NOT_CONFIGURED";
    }

    @Override
    public void storePrivate(String objectKey, byte[] bytes) {
        throw new IllegalStateException("Private object storage is NOT_CONFIGURED");
    }
}
