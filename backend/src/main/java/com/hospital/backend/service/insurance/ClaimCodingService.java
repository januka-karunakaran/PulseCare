package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.ClaimServiceLine;
import com.hospital.backend.repository.insurance.ClaimServiceLineRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClaimCodingService {
    private final ClaimServiceLineRepository lineRepository;

    public ClaimServiceLine addLine(ClaimServiceLine line) {
        if (line.getAttestedBy() == null || line.getAttestedBy().isBlank()) {
            throw new IllegalStateException("Manual coder attestation is required for claim service lines");
        }
        return lineRepository.save(line);
    }
}
