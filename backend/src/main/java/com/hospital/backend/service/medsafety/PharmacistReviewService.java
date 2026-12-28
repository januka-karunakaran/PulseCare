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
public class PharmacistReviewService {

    private final MedicationSafetyAlertRepository alertRepository;
    private final MedSafetyAlertLifecycleService lifecycleService;

    public MedicationSafetyAlert recordPharmacistReview(String alertId, String pharmacistUserId, String notes) {
        if (notes == null || notes.isBlank()) {
            throw new BadRequestException("Pharmacist clinical review notes are required");
        }
        MedicationSafetyAlert alert = lifecycleService.requireNonTerminal(alertId);
        Instant now = Instant.now();
        alert.setPharmacistReviewedByUserId(pharmacistUserId);
        alert.setPharmacistReviewedAt(now);
        alert.setPharmacistNotes(notes.trim());
        lifecycleService.appendTransition(
                alert, MedSafetyAlertStatus.PHARMACIST_REVIEWED, pharmacistUserId,
                "Pharmacist review: " + notes.trim(), now);
        return alertRepository.save(alert);
    }
}
