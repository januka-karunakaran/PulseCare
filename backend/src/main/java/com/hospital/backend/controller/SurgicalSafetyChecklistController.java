package com.hospital.backend.controller;

import com.hospital.backend.enums.SurgicalSafetyPhase;
import com.hospital.backend.model.SurgicalSafetyChecklist;
import com.hospital.backend.service.SurgicalSafetyChecklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/or/checklists")
@RequiredArgsConstructor
public class SurgicalSafetyChecklistController {

    private final SurgicalSafetyChecklistService checklistService;

    @PostMapping("/{caseId}/{phase}/sign")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<SurgicalSafetyChecklist> signPhase(
            @PathVariable String caseId,
            @PathVariable SurgicalSafetyPhase phase,
            @RequestParam(defaultValue = "v1") String templateVersion,
            @RequestBody List<String> items,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(checklistService.signPhase(caseId, phase, templateVersion, items, actor));
    }
}
