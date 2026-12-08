package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportRequest;
import com.hospital.backend.repository.transport.TransportRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DispatchQueueService {
    private final TransportRequestRepository requestRepository;

    public List<TransportRequest> getPendingQueue() {
        return requestRepository.findAll().stream()
            .filter(r -> "SUBMITTED".equals(r.getStatus()))
            .toList();
    }
}
