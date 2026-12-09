package com.hospital.backend.service.support;

import com.hospital.backend.model.support.LinenBatch;
import com.hospital.backend.repository.support.LinenBatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LinenLaundryService {

    private final LinenBatchRepository repository;

    public LinenBatch distributeCleanLinen(String batchId) {
        LinenBatch batch = repository.findById(batchId)
                .orElseThrow(() -> new IllegalArgumentException("Linen batch not found"));
        if (batch.isContaminated() || !"LAUNDERED_CLEAN".equals(batch.getStatus())) {
            throw new IllegalStateException("Cannot distribute contaminated or unlaundered linen");
        }
        batch.setStatus("DISTRIBUTED");
        return repository.save(batch);
    }
}
