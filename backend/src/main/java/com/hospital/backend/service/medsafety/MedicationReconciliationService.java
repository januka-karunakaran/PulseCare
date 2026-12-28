package com.hospital.backend.service.medsafety;

import com.hospital.backend.enums.medsafety.MedicationDiscrepancyType;
import com.hospital.backend.enums.medsafety.ReconciliationStatus;
import com.hospital.backend.model.Prescription;
import com.hospital.backend.model.medsafety.MedicationIdentity;
import com.hospital.backend.model.medsafety.MedicationReconciliationSession;
import com.hospital.backend.repository.PrescriptionRepository;
import com.hospital.backend.repository.medsafety.MedicationReconciliationSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MedicationReconciliationService {

    private final PrescriptionRepository prescriptionRepository;
    private final MedicationIdentityNormalizer normalizer;
    private final MedicationReconciliationSessionRepository sessionRepository;

    public MedicationReconciliationSession startReconciliation(
            String patientId,
            String encounterId,
            String listSource,
            List<MedicationIdentity> reportedMedications,
            String actorUserId) {
        List<Prescription> existing = prescriptionRepository.findByPatientId(patientId);
        Set<String> existingNames = new HashSet<>();
        for (Prescription p : existing) {
            if (p.getMedicines() != null) {
                for (String m : p.getMedicines()) {
                    existingNames.add(normalizer.normalizeGenericName(m));
                }
            }
        }

        List<MedicationIdentity> normalizedReported = new ArrayList<>();
        List<MedicationReconciliationSession.DiscrepancyItem> discrepancies = new ArrayList<>();
        Set<String> reportedNames = new HashSet<>();

        if (reportedMedications != null) {
            for (MedicationIdentity med : reportedMedications) {
                MedicationIdentity norm = normalizer.normalize(med);
                normalizedReported.add(norm);
                String gen = normalizer.normalizeGenericName(norm.getGenericName());
                reportedNames.add(gen);
                if (!existingNames.contains(gen)) {
                    discrepancies.add(MedicationReconciliationSession.DiscrepancyItem.builder()
                            .id(UUID.randomUUID().toString())
                            .type(MedicationDiscrepancyType.UNVERIFIED)
                            .medicationName(norm.getGenericName())
                            .details("Reported in " + listSource + " but absent from active prescriptions")
                            .resolved(false)
                            .build());
                }
            }
        }

        for (String existingMed : existingNames) {
            if (!existingMed.isBlank() && !reportedNames.contains(existingMed)) {
                discrepancies.add(MedicationReconciliationSession.DiscrepancyItem.builder()
                        .id(UUID.randomUUID().toString())
                        .type(MedicationDiscrepancyType.MISSING)
                        .medicationName(existingMed)
                        .details("Present in active prescriptions but missing from " + listSource)
                        .resolved(false)
                        .build());
            }
        }

        Instant now = Instant.now();
        return sessionRepository.save(MedicationReconciliationSession.builder()
                .patientId(patientId)
                .encounterId(encounterId)
                .listSource(listSource)
                .listRecordedAt(now)
                .status(discrepancies.isEmpty() ? ReconciliationStatus.PENDING_REVIEW : ReconciliationStatus.IN_PROGRESS)
                .reportedMedications(normalizedReported)
                .discrepancies(discrepancies)
                .initiatedByUserId(actorUserId)
                .initiatedAt(now)
                .build());
    }
}
