package com.hospital.backend.controller;

import com.hospital.backend.dto.radiology.ImagingViewerMetadataDTO;
import com.hospital.backend.model.ImagingStudyMetadata;
import com.hospital.backend.service.DicomWebAdapter;
import com.hospital.backend.service.WadoRetrievalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/radiology/viewer")
@RequiredArgsConstructor
public class ImagingViewerController {

    private final WadoRetrievalService wadoRetrievalService;
    private final DicomWebAdapter dicomWebAdapter;

    @GetMapping("/{studyInstanceUid}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'PATIENT')")
    public ResponseEntity<ImagingViewerMetadataDTO> getMetadata(
            @PathVariable String studyInstanceUid,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "";
        boolean isStaffOrAdmin = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(a -> !a.getAuthority().equals("ROLE_PATIENT"));
        ImagingStudyMetadata study = wadoRetrievalService.retrieveAuthorizedStudyMetadata(studyInstanceUid, actor, isStaffOrAdmin);
        return ResponseEntity.ok(ImagingViewerMetadataDTO.builder()
                .accessionNumber(study.getAccessionNumber())
                .studyInstanceUid(study.getStudyInstanceUid())
                .viewerMode(dicomWebAdapter.getMode())
                .seriesCount(study.getSeriesCount())
                .sopInstanceCount(study.getSopInstanceCount())
                .build());
    }
}
