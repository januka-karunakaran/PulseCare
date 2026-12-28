package com.hospital.backend.controller.lis;

import com.hospital.backend.enums.lis.LisProcessingStage;
import com.hospital.backend.model.lis.LabProcessingRecord;
import com.hospital.backend.service.lis.LisProcessingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lis/processing")
@RequiredArgsConstructor
public class LisProcessingController {

    private final LisProcessingService processingService;

    @PostMapping("/specimens/{specimenId}/start")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH')")
    public ResponseEntity<LabProcessingRecord> startProcessing(
            @PathVariable String specimenId,
            @RequestParam(required = false) String testCode,
            @RequestParam(required = false) String instrumentId,
            @RequestParam(required = false) String method
    ) {
        return new ResponseEntity<>(
                processingService.startProcessing(specimenId, testCode, instrumentId, method),
                HttpStatus.CREATED);
    }

    @PostMapping("/{recordId}/transition")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH')")
    public ResponseEntity<LabProcessingRecord> transitionStage(
            @PathVariable String recordId,
            @RequestParam LisProcessingStage targetStage,
            @RequestParam(required = false) String notes
    ) {
        return ResponseEntity.ok(processingService.transitionStage(recordId, targetStage, notes));
    }

    @GetMapping("/specimens/{specimenId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<LabProcessingRecord>> getBySpecimen(@PathVariable String specimenId) {
        return ResponseEntity.ok(processingService.getBySpecimen(specimenId));
    }
}
