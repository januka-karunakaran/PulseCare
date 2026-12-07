package com.hospital.backend.service;

public interface DicomWebAdapter {
    boolean isConfigured();
    String getMode(); // NOT_CONFIGURED_METADATA_ONLY, CONFIGURED
}
