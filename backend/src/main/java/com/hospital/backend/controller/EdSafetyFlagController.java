package com.hospital.backend.controller;

import com.hospital.backend.model.EdSafetyFlag;
import com.hospital.backend.service.EdSafetyFlagService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ed/safety-flags")
@RequiredArgsConstructor
public class EdSafetyFlagController {

    private final EdSafetyFlagService flagService;

    @PostMapping("/{visitId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<EdSafetyFlag> raise(
            @PathVariable String visitId,
            @RequestParam String flagType,
            @RequestParam(defaultValue = "v1") String policyTemplateVersion,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(flagService.raiseFlag(visitId, flagType, policyTemplateVersion, actor));
    }

    @PostMapping("/{flagId}/close")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<EdSafetyFlag> close(@PathVariable String flagId, Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.ok(flagService.closeFlag(flagId, actor));
    }
}
