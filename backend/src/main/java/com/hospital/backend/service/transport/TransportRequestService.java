package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportRequest;
import com.hospital.backend.repository.transport.TransportRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransportRequestService {
    private final TransportRequestRepository requestRepository;

    public TransportRequest submit(TransportRequest req) {
        if (req.getIdempotencyKey() != null) {
            var existing = requestRepository.findByIdempotencyKey(req.getIdempotencyKey());
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        req.setStatus("SUBMITTED");
        return requestRepository.save(req);
    }

    public List<TransportRequest> getForPatient(String patientId, String callerPatientId, boolean isStaff) {
        if (!isStaff && !patientId.equals(callerPatientId)) {
            throw new SecurityException("Patient IDOR denied");
        }
        return requestRepository.findByPatientId(patientId);
    }
}
