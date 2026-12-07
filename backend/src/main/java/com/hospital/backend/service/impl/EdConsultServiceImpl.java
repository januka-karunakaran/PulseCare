package com.hospital.backend.service.impl;

import com.hospital.backend.model.EdConsultRequest;
import com.hospital.backend.repository.EdConsultRequestRepository;
import com.hospital.backend.service.EdConsultService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EdConsultServiceImpl implements EdConsultService {

    private final EdConsultRequestRepository repository;

    @Override
    public EdConsultRequest requestConsult(String visitId, String specialty, String reason, String actorId) {
        return repository.save(EdConsultRequest.builder()
                .visitId(visitId)
                .specialty(specialty)
                .reason(reason)
                .status("REQUESTED")
                .requestedBy(actorId)
                .requestedAt(Instant.now())
                .build());
    }

    @Override
    public EdConsultRequest acceptConsult(String consultId, String specialistId) {
        EdConsultRequest req = repository.findById(consultId)
                .orElseThrow(() -> new IllegalArgumentException("Consult not found: " + consultId));
        if ("ACCEPTED".equals(req.getStatus())) {
            return req;
        }
        req.setStatus("ACCEPTED");
        req.setResponderId(specialistId);
        req.setRespondedAt(Instant.now());
        return repository.save(req);
    }
}
