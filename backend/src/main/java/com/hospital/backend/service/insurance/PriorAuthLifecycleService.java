package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.PriorAuthorizationRequest;
import com.hospital.backend.repository.insurance.PriorAuthorizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PriorAuthLifecycleService {
    private final PriorAuthorizationRepository repository;

    public PriorAuthorizationRequest approveByPayer(String preauthNumber, String externalEvidenceRef, String recordedBy) {
        if (externalEvidenceRef == null || externalEvidenceRef.isBlank() || recordedBy == null || recordedBy.isBlank()) {
            throw new IllegalStateException("External payer evidence reference and staff recorder required for approval");
        }
        PriorAuthorizationRequest req = repository.findByPreauthNumber(preauthNumber)
            .orElseThrow(() -> new IllegalArgumentException("Preauth not found: " + preauthNumber));
        req.setStatus("APPROVED_BY_PAYER");
        return repository.save(req);
    }
}
