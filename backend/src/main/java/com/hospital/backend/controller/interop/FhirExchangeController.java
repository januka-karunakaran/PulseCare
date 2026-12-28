package com.hospital.backend.controller.interop;

import com.hospital.backend.model.interop.FhirExchangeRecord;
import com.hospital.backend.repository.interop.FhirExchangeRecordRepository;
import com.hospital.backend.service.interop.fhir.FhirImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interop/fhir")
@RequiredArgsConstructor
public class FhirExchangeController {

    private final FhirImportService importService;
    private final FhirExchangeRecordRepository exchangeRepository;

    @PostMapping("/import")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<FhirExchangeRecord> importResource(
            @RequestParam String sourceOrganizationId,
            @RequestParam(required = false) String patientId,
            @RequestBody Map<String, Object> resource
    ) {
        return new ResponseEntity<>(importService.importResource(sourceOrganizationId, patientId, resource), HttpStatus.CREATED);
    }

    @GetMapping("/exchanges")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<FhirExchangeRecord>> recentExchanges() {
        return ResponseEntity.ok(exchangeRepository.findTop50ByOrderByOccurredAtDesc());
    }
}
