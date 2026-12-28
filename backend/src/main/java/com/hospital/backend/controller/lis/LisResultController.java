package com.hospital.backend.controller.lis;

import com.hospital.backend.dto.lis.LisEnterResultRequest;
import com.hospital.backend.model.LabResult;
import com.hospital.backend.service.lis.LisAbnormalFlaggingService;
import com.hospital.backend.service.lis.LisResultEntryService;
import com.hospital.backend.service.lis.LisResultEvaluationService;
import com.hospital.backend.service.lis.LisResultVerificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lis/results")
@RequiredArgsConstructor
public class LisResultController {

    private final LisResultEntryService entryService;
    private final LisResultEvaluationService evaluationService;
    private final LisAbnormalFlaggingService flaggingService;
    private final LisResultVerificationService verificationService;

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
}
