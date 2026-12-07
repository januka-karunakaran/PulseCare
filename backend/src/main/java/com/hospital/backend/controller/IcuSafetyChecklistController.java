package com.hospital.backend.controller;

import com.hospital.backend.model.IcuSafetyChecklist;
import com.hospital.backend.service.IcuSafetyChecklistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/icu/checklists")
@RequiredArgsConstructor
public class IcuSafetyChecklistController {

    private final IcuSafetyChecklistService checklistService;

    @PostMapping("/{encounterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<IcuSafetyChecklist> attest(
            @PathVariable String encounterId,
            @RequestParam String bundleName,
            @RequestParam(defaultValue = "v1") String policyVersion,
            @RequestBody List<String> items,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(checklistService.attestChecklist(encounterId, bundleName, policyVersion, items, actor));
    }
}
