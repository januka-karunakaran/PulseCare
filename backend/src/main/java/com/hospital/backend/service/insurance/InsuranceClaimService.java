package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.InsuranceClaim;
import com.hospital.backend.repository.insurance.InsuranceClaimRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InsuranceClaimService {
    private final InsuranceClaimRepository claimRepository;

    public InsuranceClaim createDraft(InsuranceClaim claim) {
        if (claim.getIdempotencyKey() != null) {
            var existing = claimRepository.findByIdempotencyKey(claim.getIdempotencyKey());
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        claim.setStatus("DRAFT");
        return claimRepository.save(claim);
    }

    public List<InsuranceClaim> getForPatient(String patientId, String callerPatientId, boolean isStaff) {
        if (!isStaff && !patientId.equals(callerPatientId)) {
            throw new SecurityException("Cross-patient claim access denied");
        }
        return claimRepository.findByPatientId(patientId);
    }
}
