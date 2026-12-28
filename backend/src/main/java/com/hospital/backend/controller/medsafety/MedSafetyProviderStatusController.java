package com.hospital.backend.controller.medsafety;

import com.hospital.backend.model.medsafety.MedSafetyConstants;
import com.hospital.backend.service.medsafety.MedicationKnowledgeProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/medication-safety")
@RequiredArgsConstructor
public class MedSafetyProviderStatusController {

    private final MedicationKnowledgeProvider knowledgeProvider;

    @GetMapping("/provider-status")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOCTOR', 'PHARMACIST')")
    public ResponseEntity<Map<String, Object>> getProviderStatus() {
        return ResponseEntity.ok(Map.of(
                "status", knowledgeProvider.getStatus(),
                "providerName", knowledgeProvider.getProviderName(),
                "knowledgeVersion", knowledgeProvider.getKnowledgeVersion(),
                "checkedAt", Instant.now().toString(),
                "disclaimer", MedSafetyConstants.SAFETY_DISCLAIMER
        ));
    }
}
