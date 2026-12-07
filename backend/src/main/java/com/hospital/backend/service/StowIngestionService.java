package com.hospital.backend.service;

import com.hospital.backend.model.ImagingStudyMetadata;

public interface StowIngestionService {
    ImagingStudyMetadata ingestStudyMetadata(String accessionNumber, String studyInstanceUid, String orderId, String patientId, int seriesCount, int sopCount);
}
