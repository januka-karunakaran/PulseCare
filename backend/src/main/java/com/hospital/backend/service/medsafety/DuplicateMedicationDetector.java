package com.hospital.backend.service.medsafety;

import com.hospital.backend.enums.medsafety.MedicationDiscrepancyType;
import com.hospital.backend.model.medsafety.MedicationIdentity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
public class DuplicateMedicationDetector {

    private final MedicationIdentityNormalizer normalizer;

    public List<DuplicateCandidate> detect(List<MedicationIdentity> medications) {
        if (medications == null || medications.size() < 2) {
            return List.of();
        }
        List<DuplicateCandidate> findings = new ArrayList<>();
        Set<String> seenKeys = new HashSet<>();
        Set<String> seenGenerics = new HashSet<>();

        for (MedicationIdentity raw : medications) {
            MedicationIdentity norm = normalizer.normalize(raw);
            String key = norm.getNormalizedKey();
            String generic = normalizer.normalizeGenericName(norm.getGenericName());

            if (!seenKeys.add(key)) {
                findings.add(new DuplicateCandidate(
                        MedicationDiscrepancyType.EXACT_DUPLICATE,
                        norm.getGenericName(),
                        key,
                        "Exact duplicate medication identity detected; clinician/pharmacist review required"
                ));
            } else if (!generic.isBlank() && !seenGenerics.add(generic)) {
                findings.add(new DuplicateCandidate(
                        MedicationDiscrepancyType.POSSIBLE_DUPLICATE,
                        norm.getGenericName(),
                        key,
                        "Same generic ingredient with different strength/form; clinician/pharmacist review required"
                ));
            }
            seenGenerics.add(generic);
        }
        return findings;
    }

    public record DuplicateCandidate(
            MedicationDiscrepancyType type,
            String genericName,
            String normalizedKey,
            String reviewPrompt
    ) {}
}
