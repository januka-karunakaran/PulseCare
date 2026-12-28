package com.hospital.backend.service.interop;

import com.hospital.backend.enums.interop.MpiMatchStatus;
import com.hospital.backend.model.Patient;
import com.hospital.backend.model.interop.MpiMatchCandidate;
import com.hospital.backend.repository.PatientRepository;
import com.hospital.backend.repository.interop.MpiMatchCandidateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MpiDuplicateInvestigationService {

    private final PatientRepository patientRepository;
    private final MpiMatchCandidateRepository candidateRepository;

    public List<MpiMatchCandidate> scanPotentialDuplicates() {
        List<Patient> patients = patientRepository.findAll();
        List<MpiMatchCandidate> flagged = new ArrayList<>();
        Instant now = Instant.now();

        for (int i = 0; i < patients.size(); i++) {
            for (int j = i + 1; j < patients.size(); j++) {
                Patient a = patients.get(i);
                Patient b = patients.get(j);
                List<String> evidence = new ArrayList<>();
                double score = 0.0;
                if (a.getPhone() != null && !a.getPhone().isBlank() && a.getPhone().equalsIgnoreCase(b.getPhone())) {
                    score += 0.45;
                    evidence.add("SHARED_PHONE");
                }
                if (a.getFullName() != null && !a.getFullName().isBlank() && a.getFullName().equalsIgnoreCase(b.getFullName())) {
                    score += 0.25;
                    evidence.add("SHARED_FULL_NAME");
                }
                if (a.getAge() != null && a.getAge().equals(b.getAge())) {
                    score += 0.15;
                    evidence.add("SHARED_AGE");
                }
                if (score >= 0.40) {
                    flagged.add(candidateRepository.save(MpiMatchCandidate.builder()
                            .candidatePatientId(a.getId())
                            .secondaryPatientId(b.getId())
                            .matchScore(Math.min(1.0, score))
                            .matchingEvidence(evidence)
                            .autoMergeAllowed(false)
                            .status(MpiMatchStatus.CANDIDATE)
                            .createdAt(now)
                            .build()));
                }
            }
        }
        return flagged;
    }
}
