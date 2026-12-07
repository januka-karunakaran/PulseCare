package com.hospital.backend.controller;

import com.hospital.backend.model.ImagingProcedureCatalog;
import com.hospital.backend.service.ImagingProcedureService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/radiology/procedures")
@RequiredArgsConstructor
public class ImagingProcedureController {

    private final ImagingProcedureService procedureService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ImagingProcedureCatalog> create(
            @RequestParam String examCode,
            @RequestParam String label,
            @RequestParam String modalityType,
            @RequestParam int durationMinutes,
            @RequestParam(defaultValue = "false") boolean contrastRequired,
            @RequestParam(required = false) String billingCode) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(procedureService.createProcedure(examCode, label, modalityType, durationMinutes, contrastRequired, billingCode));
    }
}
