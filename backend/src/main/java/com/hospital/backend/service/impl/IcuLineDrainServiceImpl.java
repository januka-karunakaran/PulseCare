package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuLineDrainEvent;
import com.hospital.backend.repository.IcuLineDrainRepository;
import com.hospital.backend.service.IcuLineDrainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class IcuLineDrainServiceImpl implements IcuLineDrainService {

    private final IcuLineDrainRepository repository;

    @Override
    public IcuLineDrainEvent recordEvent(String encounterId, String deviceType, String siteStatus, String status, String actorId) {
        return repository.save(IcuLineDrainEvent.builder()
                .encounterId(encounterId)
                .deviceType(deviceType)
                .siteStatus(siteStatus)
                .status(status)
                .documentedBy(actorId)
                .occurredAt(Instant.now())
                .build());
    }
}
