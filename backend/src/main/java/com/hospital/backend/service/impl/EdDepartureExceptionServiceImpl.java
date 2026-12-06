package com.hospital.backend.service.impl;

import com.hospital.backend.model.EdDepartureException;
import com.hospital.backend.repository.EdDepartureExceptionRepository;
import com.hospital.backend.service.EdDepartureExceptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EdDepartureExceptionServiceImpl implements EdDepartureExceptionService {

    private final EdDepartureExceptionRepository repository;

    @Override
    public EdDepartureException recordException(String visitId, String exceptionType, String reason, String actorId) {
        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException("Departure exception reason is required");
        }
        return repository.save(EdDepartureException.builder()
                .visitId(visitId)
                .exceptionType(exceptionType)
                .reason(reason)
                .signedBy(actorId)
                .recordedAt(Instant.now())
                .build());
    }
}
