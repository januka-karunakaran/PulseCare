package com.hospital.backend.service.interop;

import com.hospital.backend.enums.interop.MpiMatchStatus;
import com.hospital.backend.model.Patient;
import com.hospital.backend.model.interop.MpiMatchCandidate;
import com.hospital.backend.model.interop.PatientExternalIdentifier;
import com.hospital.backend.repository.PatientRepository;
import com.hospital.backend.repository.interop.MpiMatchCandidateRepository;
import com.hospital.backend.repository.interop.PatientExternalIdentifierRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MpiIdentityMatchingService {

    private final PatientRepository patientRepository;
    private final PatientExternalIdentifierRepository identifierRepository;
    private final MpiMatchCandidateRepository candidateRepository;

    public List<MpiMatchCandidate> findCandidates(
            String identifierSystem,
            String identifierValue,
            String fullName,
            String phone,
            String gender,
            Integer age
    ) {
        List<MpiMatchCandidate> results = new ArrayList<>();
        Optional<String> idMatchedPatient = Optional.empty();
        if (identifierSystem != null && identifierValue != null && !identifierValue.isBlank()) {
            idMatchedPatient = identifierRepository
                    .findByIdentifierSystemAndIdentifierValue(identifierSystem.trim(), identifierValue.trim())
                    .map(PatientExternalIdentifier::getPatientId);
        }

        Instant now = Instant.now();
        for (Patient p : patientRepository.findAll()) {
            double score = 0.0;
            List<String> evidence = new ArrayList<>();
            if (idMatchedPatient.isPresent() && idMatchedPatient.get().equals(p.getId())) {
                score += 0.70;
                evidence.add("EXACT_EXTERNAL_IDENTIFIER");
            }
            if (phone != null && !phone.isBlank() && phone.trim().equalsIgnoreCase(p.getPhone())) {
                score += 0.20;
                evidence.add("EXACT_PHONE");
            }
            if (fullName != null && !fullName.isBlank() && fullName.trim().equalsIgnoreCase(p.getFullName())) {
                score += 0.15;
                evidence.add("EXACT_FULL_NAME");
            }
            if (gender != null && !gender.isBlank() && gender.trim().equalsIgnoreCase(p.getGender())) {
                score += 0.05;
                evidence.add("EXACT_GENDER");
            }
            if (age != null && age.equals(p.getAge())) {
                score += 0.10;
                evidence.add("EXACT_AGE");
            }
            if (score >= 0.15) {
                results.add(candidateRepository.save(MpiMatchCandidate.builder()
                        .candidatePatientId(p.getId())
                        .externalSystem(identifierSystem)
                        .externalIdentifier(identifierValue)
                        .matchScore(Math.min(1.0, score))
                        .matchingEvidence(evidence)
                        .autoMergeAllowed(false)
                        .status(MpiMatchStatus.CANDIDATE)
                        .createdAt(now)
                        .build()));
            }
        }
        return results;
    }
}
