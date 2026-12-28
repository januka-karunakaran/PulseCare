package com.hospital.backend.controller.interop;

import com.hospital.backend.dto.interop.TerminologyValidationResultDto;
import com.hospital.backend.model.interop.FhirValidationResult;
import com.hospital.backend.repository.interop.FhirValidationResultRepository;
import com.hospital.backend.service.interop.fhir.FhirValidationEngineService;
import com.hospital.backend.service.interop.fhir.TerminologyValidationGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/interop/fhir")
@RequiredArgsConstructor
public class FhirValidationController {

    private final FhirValidationEngineService validationService;
    private final FhirValidationResultRepository validationRepository;
    private final TerminologyValidationGateway terminologyGateway;

    @PostMapping("/validate")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<FhirValidationResult> validate(@RequestBody Map<String, Object> resource) {
        return ResponseEntity.ok(validationService.validate(resource));
    }

    @GetMapping("/validations")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<List<FhirValidationResult>> recentValidations() {
        return ResponseEntity.ok(validationRepository.findTop50ByOrderByValidatedAtDesc());
    }

    @GetMapping("/terminology/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<TerminologyValidationResultDto> terminologyStatus() {
        return ResponseEntity.ok(terminologyGateway.getStatus());
    }

    @PostMapping("/terminology/validate")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'LAB_TECH')")
    public ResponseEntity<TerminologyValidationResultDto> validateCoding(
            @RequestParam String system,
            @RequestParam String code
    ) {
        return ResponseEntity.ok(terminologyGateway.validateCoding(system, code));
    }
}
