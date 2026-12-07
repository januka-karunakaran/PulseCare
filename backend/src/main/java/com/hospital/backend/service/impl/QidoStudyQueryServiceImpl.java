package com.hospital.backend.service.impl;

import com.hospital.backend.model.ImagingStudyMetadata;
import com.hospital.backend.repository.ImagingStudyMetadataRepository;
import com.hospital.backend.service.QidoStudyQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class QidoStudyQueryServiceImpl implements QidoStudyQueryService {

    private final ImagingStudyMetadataRepository repository;

    @Override
    public Page<ImagingStudyMetadata> searchStudies(String patientId, Pageable pageable) {
        if (patientId == null || patientId.isBlank()) {
            throw new IllegalArgumentException("patientId is required for QIDO-RS study query");
        }
        return repository.findAll(pageable);
    }
}
