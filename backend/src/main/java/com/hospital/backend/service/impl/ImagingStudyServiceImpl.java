package com.hospital.backend.service.impl;

import com.hospital.backend.model.ImagingStudyMetadata;
import com.hospital.backend.repository.ImagingStudyMetadataRepository;
import com.hospital.backend.service.ImagingStudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ImagingStudyServiceImpl implements ImagingStudyService {

    private final ImagingStudyMetadataRepository repository;

    @Override
    public ImagingStudyMetadata registerStudy(String accessionNumber, String studyInstanceUid, String orderId, String patientId, int seriesCount, int sopCount) {
        if (studyInstanceUid == null || !studyInstanceUid.matches("[0-9.]+")) {
            throw new IllegalArgumentException("Invalid DICOM StudyInstanceUID");
        }
        var existing = repository.findByStudyInstanceUid(studyInstanceUid);
        if (existing.isPresent()) {
            return existing.get();
        }
        return repository.save(ImagingStudyMetadata.builder()
                .accessionNumber(accessionNumber)
                .studyInstanceUid(studyInstanceUid)
                .orderId(orderId)
                .patientId(patientId)
                .seriesCount(seriesCount)
                .sopInstanceCount(sopCount)
                .sourceProvenance("METADATA_ONLY_NO_PACS")
                .registeredAt(Instant.now())
                .build());
    }
}
