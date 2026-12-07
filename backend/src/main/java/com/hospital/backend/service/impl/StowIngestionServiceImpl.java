package com.hospital.backend.service.impl;

import com.hospital.backend.model.ImagingStudyMetadata;
import com.hospital.backend.service.DicomWebAdapter;
import com.hospital.backend.service.ImagingStudyService;
import com.hospital.backend.service.StowIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StowIngestionServiceImpl implements StowIngestionService {

    private final DicomWebAdapter dicomWebAdapter;
    private final ImagingStudyService imagingStudyService;

    @Override
    public ImagingStudyMetadata ingestStudyMetadata(String accessionNumber, String studyInstanceUid, String orderId, String patientId, int seriesCount, int sopCount) {
        if (!dicomWebAdapter.isConfigured()) {
            throw new IllegalStateException("STOW-RS ingestion is disabled: PACS is not configured");
        }
        return imagingStudyService.registerStudy(accessionNumber, studyInstanceUid, orderId, patientId, seriesCount, sopCount);
    }
}
