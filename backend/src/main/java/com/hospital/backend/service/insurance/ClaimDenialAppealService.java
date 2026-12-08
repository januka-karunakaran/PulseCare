package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.ClaimDenialAppeal;
import com.hospital.backend.repository.insurance.ClaimDenialAppealRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClaimDenialAppealService {
    private final ClaimDenialAppealRepository appealRepository;

    public ClaimDenialAppeal openAppeal(ClaimDenialAppeal appeal) {
        if (appealRepository.findByClaimNumber(appeal.getClaimNumber()).isPresent()) {
            throw new IllegalStateException("Duplicate appeal already exists for claim: " + appeal.getClaimNumber());
        }
        appeal.setStatus("OPEN");
        return appealRepository.save(appeal);
    }
}
