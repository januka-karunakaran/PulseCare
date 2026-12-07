package com.hospital.backend.controller;

import com.hospital.backend.model.IcuDisposition;
import com.hospital.backend.service.IcuDispositionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/icu/dispositions")
@RequiredArgsConstructor
public class IcuDispositionController {

    private final IcuDispositionService dispositionService;

    @PostMapping("/{encounterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<IcuDisposition> approve(
            @PathVariable String encounterId,
            @RequestParam String dispositionType,
            @RequestParam(required = false) String destinationRefId,
            @RequestParam(required = false) String idempotencyKey,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(dispositionService.approveTransferOrDischarge(encounterId, dispositionType, destinationRefId, idempotencyKey, actor));
    }
}
