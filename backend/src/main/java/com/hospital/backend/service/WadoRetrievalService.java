package com.hospital.backend.service;

import com.hospital.backend.model.ImagingStudyMetadata;

public interface WadoRetrievalService {
    ImagingStudyMetadata retrieveAuthorizedStudyMetadata(String studyInstanceUid, String actorId, boolean isStaffOrAdmin);
}
