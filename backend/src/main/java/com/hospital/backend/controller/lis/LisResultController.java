package com.hospital.backend.controller.lis;

import com.hospital.backend.dto.lis.LisEnterResultRequest;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.model.lis.LabResultVerificationRecord;
import com.hospital.backend.service.lis.LisAbnormalFlaggingService;
import com.hospital.backend.service.lis.LisResultEntryService;
import com.hospital.backend.service.lis.LisResultEvaluationService;
import com.hospital.backend.service.lis.LisResultPublicationService;
import com.hospital.backend.service.lis.LisResultVerificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lis/results")
@RequiredArgsConstructor
public class LisResultController {

    private final LisResultEntryService entryService;
    private final LisResultEvaluationService evaluationService;
    private final LisAbnormalFlaggingService flaggingService;
    private final LisResultVerificationService verificationService;
    private final LisResultPublicationService publicationService;

    @PostMapping("/orders/{orderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<LabResult> enterResult(
            @PathVariable String orderId,
            @Valid @RequestBody LisEnterResultRequest request
    ) {
        return new ResponseEntity<>(entryService.enterResult(orderId, request), HttpStatus.CREATED);
    }

    @PostMapping("/{resultId}/evaluate-range")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<LabResult> evaluateRange(@PathVariable String resultId) {
        return ResponseEntity.ok(evaluationService.applyReferenceRange(resultId));
    }

    @PostMapping("/{resultId}/evaluate-flags")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<LabResult> evaluateFlags(@PathVariable String resultId) {
        return ResponseEntity.ok(flaggingService.evaluateFlags(resultId));
    }

    @PostMapping("/{resultId}/verify")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<LabResult> verifyResult(
            @PathVariable String resultId,
            @RequestParam(required = false) String notes
    ) {
        return ResponseEntity.ok(verificationService.verifyResult(resultId, notes));
    }

    @PostMapping("/{resultId}/release")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<LabResult> releaseResult(
            @PathVariable String resultId,
            @RequestParam(required = false) String notes
    ) {
        return ResponseEntity.ok(publicationService.authorizeAndRelease(resultId, notes));
    }

    @PostMapping("/{resultId}/amend")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<LabResult> amendResult(
            @PathVariable String resultId,
            @RequestParam String reason,
            @Valid @RequestBody LisEnterResultRequest request
    ) {
        return new ResponseEntity<>(publicationService.amendPublishedResult(resultId, request, reason), HttpStatus.CREATED);
    }

    @GetMapping("/{resultId}/history")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<LabResultVerificationRecord>> getResultHistory(@PathVariable String resultId) {
        return ResponseEntity.ok(publicationService.getPublicationHistory(resultId));
    }
}
