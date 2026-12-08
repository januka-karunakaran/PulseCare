package com.hospital.backend.service.ehr;

public interface EhrBinaryStorageAdapter {
    String getStorageStatus();
    void storePrivate(String objectKey, byte[] bytes);
}
