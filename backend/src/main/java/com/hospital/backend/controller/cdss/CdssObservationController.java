package com.hospital.backend.controller.cdss;

import com.hospital.backend.model.ClinicalObservation;
import com.hospital.backend.repository.ClinicalObservationRepository;
import com.hospital.backend.service.cdss.CdssObservationValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/cdss/observations")
@RequiredArgsConstructor
public class CdssObservationController {

    private final ClinicalObservationRepository observationRepository;
    private final CdssObservationValidator validator;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<ClinicalObservation> recordObservation(
            @RequestBody ClinicalObservation observation,
            Authentication authentication) {
        validator.validateForCdss(observation);
        if (observation.getObservedAt() == null) {
            observation.setObservedAt(Instant.now());
        }
        if (observation.getObservationSource() == null) {
            observation.setObservationSource("MANUAL_ENTRY");
        }
        if (authentication != null) {
            observation.setRecordedByUserId(authentication.getName());
        }
        return ResponseEntity.ok(observationRepository.save(observation));
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR')")
    public ResponseEntity<List<ClinicalObservation>> getPatientObservations(@PathVariable String patientId) {
        return ResponseEntity.ok(observationRepository.findByPatientIdOrderByObservedAtDesc(patientId));
    }
}
