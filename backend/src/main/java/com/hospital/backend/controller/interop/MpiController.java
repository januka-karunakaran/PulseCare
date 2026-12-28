package com.hospital.backend.controller.interop;

import com.hospital.backend.model.interop.MpiMatchCandidate;
import com.hospital.backend.model.interop.PatientExternalIdentifier;
import com.hospital.backend.model.interop.PatientIdentityMergeRequest;
import com.hospital.backend.service.interop.MpiDuplicateInvestigationService;
import com.hospital.backend.service.interop.MpiIdentityMatchingService;
import com.hospital.backend.service.interop.MpiMatchReviewService;
import com.hospital.backend.service.interop.MpiMergeGovernanceService;
import com.hospital.backend.service.interop.PatientIdentifierService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interop/mpi")
@RequiredArgsConstructor
public class MpiController {

    private final PatientIdentifierService identifierService;
    private final MpiIdentityMatchingService matchingService;
    private final MpiMatchReviewService reviewService;
    private final MpiDuplicateInvestigationService duplicateService;
    private final MpiMergeGovernanceService mergeGovernanceService;

    @PostMapping("/identifiers")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<PatientExternalIdentifier> registerIdentifier(
            @RequestParam String patientId,
            @RequestParam String system,
            @RequestParam String value,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String assigningAuthority,
            @RequestParam(required = false) String sourceOrganizationId
    ) {
        return new ResponseEntity<>(identifierService.registerIdentifier(
                patientId, system, value, type, assigningAuthority, sourceOrganizationId), HttpStatus.CREATED);
    }

    @GetMapping("/identifiers/patients/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<PatientExternalIdentifier>> getIdentifiers(@PathVariable String patientId) {
        return ResponseEntity.ok(identifierService.getPatientIdentifiers(patientId));
    }

    @PostMapping("/match")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<List<MpiMatchCandidate>> findCandidates(
            @RequestParam(required = false) String identifierSystem,
            @RequestParam(required = false) String identifierValue,
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) Integer age
    ) {
        return ResponseEntity.ok(matchingService.findCandidates(
                identifierSystem, identifierValue, fullName, phone, gender, age));
    }

    @GetMapping("/candidates/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<List<MpiMatchCandidate>> pendingCandidates() {
        return ResponseEntity.ok(reviewService.getPendingCandidates());
    }

    @PostMapping("/candidates/{candidateId}/review")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<MpiMatchCandidate> reviewCandidate(
            @PathVariable String candidateId,
            @RequestParam boolean confirmMatch,
            @RequestParam String reason
    ) {
        return ResponseEntity.ok(reviewService.reviewCandidate(candidateId, confirmMatch, reason));
    }

    @PostMapping("/duplicates/scan")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<List<MpiMatchCandidate>> scanDuplicates() {
        return ResponseEntity.ok(duplicateService.scanPotentialDuplicates());
    }

    @PostMapping("/merge-requests")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<PatientIdentityMergeRequest> requestMerge(
            @RequestParam String survivingPatientId,
            @RequestParam String sourcePatientId,
            @RequestParam String reason
    ) {
        return new ResponseEntity<>(mergeGovernanceService.requestMerge(survivingPatientId, sourcePatientId, reason), HttpStatus.CREATED);
    }

    @PostMapping("/merge-requests/{mergeRequestId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PatientIdentityMergeRequest> approveMerge(@PathVariable String mergeRequestId) {
        return ResponseEntity.ok(mergeGovernanceService.approveMerge(mergeRequestId));
    }

    @GetMapping("/merge-requests/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<List<PatientIdentityMergeRequest>> pendingMerges() {
        return ResponseEntity.ok(mergeGovernanceService.getPendingMergeRequests());
    }
}
