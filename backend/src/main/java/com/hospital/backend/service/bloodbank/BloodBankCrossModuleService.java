package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.TransfusionRequest;
import com.hospital.backend.repository.bloodbank.TransfusionRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class BloodBankCrossModuleService {
    private static final Set<String> ALLOWED_CONTEXTS = Set.of("ED", "ICU", "OR", "INPATIENT");
    private final TransfusionRequestRepository requestRepository;

    public TransfusionRequest createContextLinkedRequest(TransfusionRequest req, String clinicalContext) {
        if (!ALLOWED_CONTEXTS.contains(clinicalContext)) {
            throw new IllegalArgumentException("Unsupported clinical context: " + clinicalContext);
        }
        return requestRepository.save(req);
    }
}
