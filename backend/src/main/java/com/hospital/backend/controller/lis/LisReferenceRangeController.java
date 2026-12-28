package com.hospital.backend.controller.lis;

import com.hospital.backend.dto.lis.CreateReferenceRangeRequest;
import com.hospital.backend.model.lis.LabReferenceRange;
import com.hospital.backend.service.lis.LisReferenceRangeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lis/reference-ranges")
@RequiredArgsConstructor
public class LisReferenceRangeController {

    private final LisReferenceRangeService referenceRangeService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<LabReferenceRange> createDraft(@Valid @RequestBody CreateReferenceRangeRequest request) {
        return new ResponseEntity<>(referenceRangeService.createDraftRange(request), HttpStatus.CREATED);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<LabReferenceRange> approve(@PathVariable String id) {
        return ResponseEntity.ok(referenceRangeService.approveRange(id));
    }

    @PostMapping("/{id}/retire")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LabReferenceRange> retire(@PathVariable String id) {
        return ResponseEntity.ok(referenceRangeService.retireRange(id));
    }

    @GetMapping("/tests/{testCode}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<LabReferenceRange>> getForTest(@PathVariable String testCode) {
        return ResponseEntity.ok(referenceRangeService.getRangesForTest(testCode));
    }
}
