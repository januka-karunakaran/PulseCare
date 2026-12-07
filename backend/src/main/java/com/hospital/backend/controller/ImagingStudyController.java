package com.hospital.backend.controller;

import com.hospital.backend.model.ImagingStudyMetadata;
import com.hospital.backend.service.ImagingStudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/radiology/studies")
@RequiredArgsConstructor
public class ImagingStudyController {

    private final ImagingStudyService studyService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'LAB_TECHNICIAN', 'DOCTOR')")
    public ResponseEntity<ImagingStudyMetadata> register(
            @RequestParam String accessionNumber,
            @RequestParam String studyInstanceUid,
            @RequestParam String orderId,
            @RequestParam String patientId,
            @RequestParam(defaultValue = "0") int seriesCount,
            @RequestParam(defaultValue = "0") int sopCount) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studyService.registerStudy(accessionNumber, studyInstanceUid, orderId, patientId, seriesCount, sopCount));
    }
}
