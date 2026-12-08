package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.ClaimAdjustmentWriteOff;
import com.hospital.backend.repository.insurance.ClaimAdjustmentWriteOffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClaimAdjustmentWriteOffService {
    private final ClaimAdjustmentWriteOffRepository repository;

    public ClaimAdjustmentWriteOff apply(ClaimAdjustmentWriteOff adj) {
        if (adj.getApprovedBy() == null || adj.getApprovedBy().isBlank() || adj.getApprovedBy().equals(adj.getRequestedBy())) {
            throw new SecurityException("Maker-checker approval required for adjustment/write-off");
        }
        if (adj.getIdempotencyKey() != null) {
            var existing = repository.findByIdempotencyKey(adj.getIdempotencyKey());
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        return repository.save(adj);
    }
}
