package com.hospital.backend.controller.interop;

import com.hospital.backend.model.interop.FhirExchangeRecord;
import com.hospital.backend.repository.interop.FhirExchangeRecordRepository;
import com.hospital.backend.service.interop.fhir.FhirExportService;
import com.hospital.backend.service.interop.fhir.FhirImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/interop/fhir")
@RequiredArgsConstructor
public class FhirExchangeController {

    private final FhirImportService importService;
    private final FhirExportService exportService;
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

    @GetMapping("/export/patients/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PATIENT')")
    public ResponseEntity<Map<String, Object>> exportPatient(
            @PathVariable String patientId,
            @RequestParam(required = false) Set<String> resourceTypes
    ) {
        return ResponseEntity.ok(exportService.exportPatientBundle(patientId, resourceTypes));
    }
}
