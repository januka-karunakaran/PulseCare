package com.hospital.backend.controller;

import com.hospital.backend.model.IcuRespiratoryRecord;
import com.hospital.backend.service.IcuRespiratoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/icu/respiratory")
@RequiredArgsConstructor
public class IcuRespiratoryController {

    private final IcuRespiratoryService respiratoryService;

    @PostMapping("/{encounterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<IcuRespiratoryRecord> record(
            @PathVariable String encounterId,
            @RequestParam String supportMode,
            @RequestParam String recordedSettings,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(respiratoryService.recordSupport(encounterId, supportMode, recordedSettings, actor));
    }
}
