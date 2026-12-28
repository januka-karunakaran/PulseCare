package com.hospital.backend.service.medsafety;

import com.hospital.backend.enums.medsafety.MedSafetyAlertStatus;
import com.hospital.backend.exception.BadRequestException;
import com.hospital.backend.model.medsafety.MedicationSafetyAlert;
import com.hospital.backend.repository.medsafety.MedicationSafetyAlertRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class PrescriberAcknowledgementService {

    private final MedicationSafetyAlertRepository alertRepository;
    private final MedSafetyAlertLifecycleService lifecycleService;

    public MedicationSafetyAlert acknowledge(String alertId, String prescriberUserId, String decision) {
        if (decision == null || decision.isBlank()) {
            throw new BadRequestException("Prescriber acknowledgement decision is required");
        }
        MedicationSafetyAlert alert = lifecycleService.requireNonTerminal(alertId);
        Instant now = Instant.now();
        alert.setPrescriberAcknowledgedByUserId(prescriberUserId);
        alert.setPrescriberAcknowledgedAt(now);
        alert.setPrescriberDecision(decision.trim());
        lifecycleService.appendTransition(
                alert, MedSafetyAlertStatus.PRESCRIBER_ACKNOWLEDGED, prescriberUserId,
                "Prescriber acknowledged: " + decision.trim(), now);
        return alertRepository.save(alert);
    }
}
