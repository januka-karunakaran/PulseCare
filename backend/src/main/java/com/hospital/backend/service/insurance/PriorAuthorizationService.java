package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.PriorAuthorizationRequest;
import com.hospital.backend.repository.insurance.PriorAuthorizationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PriorAuthorizationService {
    private final PriorAuthorizationRepository repository;

    public PriorAuthorizationRequest submit(PriorAuthorizationRequest req) {
        if (req.getIdempotencyKey() != null) {
            var existing = repository.findByIdempotencyKey(req.getIdempotencyKey());
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        req.setStatus("PENDING");
        return repository.save(req);
    }
}
