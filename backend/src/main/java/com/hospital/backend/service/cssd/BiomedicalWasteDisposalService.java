package com.hospital.backend.service.cssd;

import com.hospital.backend.model.cssd.BiomedicalWasteBatch;
import com.hospital.backend.repository.cssd.BiomedicalWasteBatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BiomedicalWasteDisposalService {

    private final BiomedicalWasteBatchRepository repository;

    public String getExternalDisposalProviderStatus() {
        return "NOT_CONFIGURED";
    }

    public BiomedicalWasteBatch confirmDisposal(String batchId, String disposalEvidenceRef, String reviewerId) {
        if (disposalEvidenceRef == null || disposalEvidenceRef.isBlank()
                || reviewerId == null || reviewerId.isBlank()) {
            throw new IllegalStateException("Disposal evidence and authorized reviewer are required");
        }
        BiomedicalWasteBatch batch = repository.findById(batchId)
                .orElseThrow(() -> new IllegalArgumentException("Waste batch not found"));
        batch.setDisposalEvidenceRef(disposalEvidenceRef);
        batch.setStatus("DISPOSED_VERIFIED");
        return repository.save(batch);
    }
}
