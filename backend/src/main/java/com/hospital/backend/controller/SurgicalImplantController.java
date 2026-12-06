package com.hospital.backend.controller;

import com.hospital.backend.model.SurgicalImplantRecord;
import com.hospital.backend.service.SurgicalImplantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/or/implants")
@RequiredArgsConstructor
public class SurgicalImplantController {

    private final SurgicalImplantService implantService;

    @PostMapping("/{caseId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'NURSE')")
    public ResponseEntity<SurgicalImplantRecord> recordImplant(
            @PathVariable String caseId,
            @RequestParam String patientId,
            @RequestParam String udiOrSerial,
            @RequestParam String lotNumber,
            @RequestParam String manufacturer,
            @RequestParam(defaultValue = "false") boolean recalled,
            @RequestParam BigDecimal unitCost,
            Authentication authentication) {
        String actor = authentication != null ? authentication.getName() : "system";
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(implantService.recordImplant(caseId, patientId, udiOrSerial, lotNumber, manufacturer, recalled, unitCost, actor));
    }
}
