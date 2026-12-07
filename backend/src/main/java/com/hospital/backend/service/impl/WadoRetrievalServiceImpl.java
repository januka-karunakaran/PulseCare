package com.hospital.backend.service.impl;

import com.hospital.backend.model.ImagingStudyMetadata;
import com.hospital.backend.repository.ImagingStudyMetadataRepository;
import com.hospital.backend.service.WadoRetrievalService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WadoRetrievalServiceImpl implements WadoRetrievalService {

    private final ImagingStudyMetadataRepository repository;

    @Override
    public ImagingStudyMetadata retrieveAuthorizedStudyMetadata(String studyInstanceUid, String actorId, boolean isStaffOrAdmin) {
        ImagingStudyMetadata study = repository.findByStudyInstanceUid(studyInstanceUid)
                .orElseThrow(() -> new IllegalArgumentException("Study not found: " + studyInstanceUid));
        if (!isStaffOrAdmin && !study.getPatientId().equals(actorId)) {
            throw new AccessDeniedException("Access denied to imaging study");
        }
        return study;
    }
}
