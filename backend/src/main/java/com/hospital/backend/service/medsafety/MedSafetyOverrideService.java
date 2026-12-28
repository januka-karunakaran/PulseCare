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
public class MedSafetyOverrideService {

    private final MedicationSafetyAlertRepository alertRepository;
    private final MedSafetyAlertLifecycleService lifecycleService;

    public MedicationSafetyAlert overrideAlert(String alertId, String actorUserId, String reason) {
        if (reason == null || reason.trim().length() < 10) {
            throw new BadRequestException("A meaningful clinical override rationale (min 10 characters) is required");
        }
        MedicationSafetyAlert alert = lifecycleService.requireNonTerminal(alertId);
        Instant now = Instant.now();
        alert.setOverriddenByUserId(actorUserId);
        alert.setOverriddenAt(now);
        alert.setOverrideReason(reason.trim());
        lifecycleService.appendTransition(
                alert, MedSafetyAlertStatus.OVERRIDDEN, actorUserId,
                "Override: " + reason.trim(), now);
        return alertRepository.save(alert);
    }
}
