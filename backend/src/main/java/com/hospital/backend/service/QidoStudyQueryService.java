package com.hospital.backend.service;

import com.hospital.backend.model.ImagingStudyMetadata;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface QidoStudyQueryService {
    Page<ImagingStudyMetadata> searchStudies(String patientId, Pageable pageable);
}
