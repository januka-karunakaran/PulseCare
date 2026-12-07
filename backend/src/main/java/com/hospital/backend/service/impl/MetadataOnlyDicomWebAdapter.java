package com.hospital.backend.service.impl;

import com.hospital.backend.service.DicomWebAdapter;
import org.springframework.stereotype.Service;

@Service
public class MetadataOnlyDicomWebAdapter implements DicomWebAdapter {

    @Override
    public boolean isConfigured() {
        return false;
    }

    @Override
    public String getMode() {
        return "NOT_CONFIGURED_METADATA_ONLY";
    }
}
