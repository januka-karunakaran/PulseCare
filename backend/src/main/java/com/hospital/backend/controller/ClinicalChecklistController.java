package com.hospital.backend.controller;

import com.hospital.backend.dto.common.ApiResponse;
import com.hospital.backend.enums.ChecklistType;
import com.hospital.backend.model.ClinicalChecklist;
import com.hospital.backend.model.User;
import com.hospital.backend.security.AuthorizationService;
import com.hospital.backend.service.ClinicalChecklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/coordination/checklists")
@RequiredArgsConstructor
public class ClinicalChecklistController {

    private final ClinicalChecklistService checklistService;
    private final AuthorizationService authz;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<ApiResponse<ClinicalChecklist>> createChecklist(
            @RequestParam String patientId,
            @RequestParam(required = false) String admissionId,
            @RequestParam ChecklistType type,
            @RequestBody List<ClinicalChecklist.ChecklistItem> items) {
        ClinicalChecklist created = checklistService.createChecklist(patientId, admissionId, type, items);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Clinical checklist created", created));
    }

    @PutMapping("/{id}/items/{itemCode}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE', 'LAB_TECH')")
    public ResponseEntity<ApiResponse<ClinicalChecklist>> toggleItem(
            @PathVariable String id,
            @PathVariable String itemCode,
            @RequestParam boolean checked) {
        User user = authz.getCurrentUser();
        ClinicalChecklist updated = checklistService.toggleItem(id, itemCode, checked, user.getId());
        return ResponseEntity.ok(ApiResponse.success("Checklist item updated", updated));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasRole('ADMIN') or @authz.canAccessPatient(#patientId)")
    public ResponseEntity<ApiResponse<List<ClinicalChecklist>>> getPatientChecklists(@PathVariable String patientId) {
        return ResponseEntity.ok(ApiResponse.success("Patient checklists retrieved",
                checklistService.getPatientChecklists(patientId)));
    }
}
