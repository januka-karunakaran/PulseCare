package com.hospital.backend.controller.interop;

import com.hospital.backend.model.interop.PatientExternalIdentifier;
import com.hospital.backend.service.interop.PatientIdentifierService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interop/mpi")
@RequiredArgsConstructor
public class MpiController {

    private final PatientIdentifierService identifierService;

    @PostMapping("/identifiers")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<PatientExternalIdentifier> registerIdentifier(
            @RequestParam String patientId,
            @RequestParam String system,
            @RequestParam String value,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String assigningAuthority,
            @RequestParam(required = false) String sourceOrganizationId
    ) {
        return new ResponseEntity<>(identifierService.registerIdentifier(
                patientId, system, value, type, assigningAuthority, sourceOrganizationId), HttpStatus.CREATED);
    }

    @GetMapping("/identifiers/patients/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<PatientExternalIdentifier>> getIdentifiers(@PathVariable String patientId) {
        return ResponseEntity.ok(identifierService.getPatientIdentifiers(patientId));
    }
}
