package com.hospital.backend.controller.lis;

import com.hospital.backend.dto.lis.RecordQcRequest;
import com.hospital.backend.model.lis.LabQualityControlRecord;
import com.hospital.backend.service.lis.LisQualityControlService;
import com.hospital.backend.service.lis.LisQualityControlWorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/lis/qc")
@RequiredArgsConstructor
public class LisQualityControlController {

    private final LisQualityControlService qcService;
    private final LisQualityControlWorkflowService qcWorkflowService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH')")
    public ResponseEntity<LabQualityControlRecord> recordQc(@Valid @RequestBody RecordQcRequest request) {
        return new ResponseEntity<>(qcService.recordQcRun(request), HttpStatus.CREATED);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<List<LabQualityControlRecord>> getRecentQc() {
        return ResponseEntity.ok(qcService.getRecentQc());
    }

    @PostMapping("/{qcId}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<LabQualityControlRecord> approveQc(@PathVariable String qcId) {
        return ResponseEntity.ok(qcWorkflowService.approveQc(qcId));
    }

    @GetMapping("/tests/{testCode}/release-eligible")
    @PreAuthorize("hasAnyRole('ADMIN', 'LAB_TECH', 'DOCTOR')")
    public ResponseEntity<Map<String, Object>> isReleaseEligible(@PathVariable String testCode) {
        boolean allowed = qcWorkflowService.isReleaseAllowedForTest(testCode);
        return ResponseEntity.ok(Map.of("testCode", testCode.toUpperCase(), "releaseAllowed", allowed));
    }
}
