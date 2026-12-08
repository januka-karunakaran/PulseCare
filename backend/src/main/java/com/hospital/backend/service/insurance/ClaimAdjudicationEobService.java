package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.ClaimAdjudicationEob;
import com.hospital.backend.repository.insurance.ClaimAdjudicationEobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ClaimAdjudicationEobService {
    private final ClaimAdjudicationEobRepository eobRepository;

    public ClaimAdjudicationEob recordEob(ClaimAdjudicationEob eob) {
        if (eob.getPayerSourceRef() == null || eob.getPayerSourceRef().isBlank()) {
            throw new IllegalArgumentException("Payer source reference is required for EOB");
        }
        if (eob.getPaidAmount() != null && eob.getPaidAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Negative paid amount not permitted");
        }
        eob.setImmutable(true);
        return eobRepository.save(eob);
    }
}
