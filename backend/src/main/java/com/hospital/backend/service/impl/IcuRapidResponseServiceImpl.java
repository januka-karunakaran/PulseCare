package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuRapidResponseEvent;
import com.hospital.backend.repository.IcuRapidResponseRepository;
import com.hospital.backend.service.IcuRapidResponseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class IcuRapidResponseServiceImpl implements IcuRapidResponseService {

    private final IcuRapidResponseRepository repository;

    @Override
    public IcuRapidResponseEvent initiate(String encounterId, String reason, String actorId) {
        return repository.save(IcuRapidResponseEvent.builder()
                .encounterId(encounterId)
                .reason(reason)
                .initiatedBy(actorId)
                .initiatedAt(Instant.now())
                .acknowledged(false)
                .build());
    }

    @Override
    public IcuRapidResponseEvent acknowledge(String eventId, String actorId) {
        IcuRapidResponseEvent ev = repository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Rapid response event not found: " + eventId));
        ev.setAcknowledged(true);
        ev.setAcknowledgedBy(actorId);
        ev.setAcknowledgedAt(Instant.now());
        return repository.save(ev);
    }
}
