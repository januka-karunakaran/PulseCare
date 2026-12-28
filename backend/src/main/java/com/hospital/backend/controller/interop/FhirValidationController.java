package com.hospital.backend.controller.interop;

import com.hospital.backend.model.interop.FhirValidationResult;
import com.hospital.backend.repository.interop.FhirValidationResultRepository;
import com.hospital.backend.service.interop.fhir.FhirValidationEngineService;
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
}
