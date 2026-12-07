package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.TransfusionRequest;
import com.hospital.backend.repository.bloodbank.TransfusionRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransfusionRequestService {
    private final TransfusionRequestRepository requestRepository;

    public TransfusionRequest createRequest(TransfusionRequest req) {
        if (req.getIdempotencyKey() != null) {
            var existing = requestRepository.findByIdempotencyKey(req.getIdempotencyKey());
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        req.setStatus("PENDING");
        return requestRepository.save(req);
    }

    public List<TransfusionRequest> getForPatient(String patientId, String callerPatientId, boolean isStaff) {
        if (!isStaff && !patientId.equals(callerPatientId)) {
            throw new SecurityException("Patient IDOR denied");
        }
        return requestRepository.findByPatientId(patientId);
    }
}
