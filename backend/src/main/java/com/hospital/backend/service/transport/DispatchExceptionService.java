package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.AmbulanceDispatch;
import com.hospital.backend.repository.transport.AmbulanceDispatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DispatchExceptionService {
    private final AmbulanceDispatchRepository dispatchRepository;

    public AmbulanceDispatch recordException(String dispatchNumber, String targetStatus, String reason, String approvedBy) {
        if (reason == null || reason.isBlank() || approvedBy == null || approvedBy.isBlank()) {
            throw new IllegalArgumentException("Explicit reason and human approval required for dispatch exception");
        }
        AmbulanceDispatch d = dispatchRepository.findByDispatchNumber(dispatchNumber)
            .orElseThrow(() -> new IllegalArgumentException("Dispatch not found: " + dispatchNumber));
        d.setStatus(targetStatus);
        return dispatchRepository.save(d);
    }
}
