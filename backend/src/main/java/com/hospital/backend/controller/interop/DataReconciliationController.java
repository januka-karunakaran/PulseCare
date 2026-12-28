package com.hospital.backend.controller.interop;

import com.hospital.backend.model.interop.ExternalReconciliationConflict;
import com.hospital.backend.service.interop.DataReconciliationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interop/reconciliation")
@RequiredArgsConstructor
public class DataReconciliationController {

    private final DataReconciliationService reconciliationService;

    @PostMapping("/patients/{patientId}/check")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<List<ExternalReconciliationConflict>> checkConflicts(
            @PathVariable String patientId,
            @RequestParam String sourceOrganizationId,
            @RequestBody Map<String, String> externalFields
    ) {
        return ResponseEntity.ok(reconciliationService.detectPatientDemographicsConflicts(
                patientId, sourceOrganizationId, externalFields));
    }

    @PostMapping("/conflicts/{conflictId}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<ExternalReconciliationConflict> resolve(
            @PathVariable String conflictId,
            @RequestParam String decision,
            @RequestParam(required = false) String notes
    ) {
        return ResponseEntity.ok(reconciliationService.resolveConflict(conflictId, decision, notes));
    }

    @GetMapping("/conflicts/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<List<ExternalReconciliationConflict>> pending() {
        return ResponseEntity.ok(reconciliationService.getPendingConflicts());
    }
}
