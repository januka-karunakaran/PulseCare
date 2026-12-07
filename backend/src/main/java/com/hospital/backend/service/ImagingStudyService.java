package com.hospital.backend.service;

import com.hospital.backend.model.ImagingStudyMetadata;

public interface ImagingStudyService {
    ImagingStudyMetadata registerStudy(String accessionNumber, String studyInstanceUid, String orderId, String patientId, int seriesCount, int sopCount);
}
