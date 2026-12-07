package com.hospital.backend.controller;

import com.hospital.backend.model.IcuDiagnosticAck;
import com.hospital.backend.service.IcuDiagnosticAckService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/icu/diagnostics")
@RequiredArgsConstructor
public class IcuDiagnosticController {

    private final IcuDiagnosticAckService ackService;

    @PostMapping("/{encounterId}/{labResultId}/acknowledge")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<IcuDiagnosticAck> acknowledge(
            @PathVariable String encounterId,
            @PathVariable String labResultId,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ackService.acknowledgeResult(encounterId, labResultId, actor));
    }
}
