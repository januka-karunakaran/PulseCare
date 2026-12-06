package com.hospital.backend.controller;

import com.hospital.backend.model.EdDisposition;
import com.hospital.backend.service.EdDispositionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ed/dispositions")
@RequiredArgsConstructor
public class EdDispositionController {

    private final EdDispositionService dispositionService;

    @PostMapping("/{visitId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<EdDisposition> approve(
            @PathVariable String visitId,
            @RequestParam String dispositionType,
            @RequestParam(required = false) String targetRefId,
            @RequestParam(required = false) String idempotencyKey,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(dispositionService.approveDisposition(visitId, dispositionType, targetRefId, idempotencyKey, actor));
    }
}
