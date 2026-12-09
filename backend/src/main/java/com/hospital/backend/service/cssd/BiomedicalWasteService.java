package com.hospital.backend.service.cssd;

import com.hospital.backend.model.cssd.BiomedicalWasteBatch;
import com.hospital.backend.repository.cssd.BiomedicalWasteBatchRepository;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BiomedicalWasteService {

    private final BiomedicalWasteBatchRepository repository;

    public BiomedicalWasteBatch collectWaste(BiomedicalWasteBatch batch) {
        if (batch.getQuantity() == null || batch.getQuantity().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Waste quantity must be positive");
        }
        if (batch.getUnit() == null || batch.getUnit().isBlank()) {
            throw new IllegalArgumentException("Measurement unit is required");
        }
        batch.setStatus("COLLECTED");
        batch.setCollectedAtUtc(Instant.now());
        return repository.save(batch);
    }
}
