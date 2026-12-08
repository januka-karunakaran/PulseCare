package com.hospital.backend.service.transport;

import com.hospital.backend.repository.transport.TransportHandoverRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EdArrivalReconciliationService {
    private final TransportHandoverRepository handoverRepository;

    public boolean isHandoverCompletedForEd(String dispatchNumber) {
        return handoverRepository.findByDispatchNumber(dispatchNumber).isPresent();
    }
}
