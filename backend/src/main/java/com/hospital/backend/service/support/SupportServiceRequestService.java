package com.hospital.backend.service.support;

import com.hospital.backend.model.support.SupportServiceRequest;
import com.hospital.backend.repository.support.SupportServiceRequestRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SupportServiceRequestService {

    private final SupportServiceRequestRepository repository;

    public SupportServiceRequest submit(SupportServiceRequest req) {
        req.setStatus("OPEN");
        req.setCreatedAtUtc(Instant.now());
        return repository.save(req);
    }
}
