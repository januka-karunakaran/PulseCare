package com.hospital.backend.service.impl;

import com.hospital.backend.model.EdNotificationEvent;
import com.hospital.backend.repository.EdNotificationRepository;
import com.hospital.backend.service.EdNotificationService;
import com.hospital.backend.util.PhiRedactionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EdNotificationServiceImpl implements EdNotificationService {

    private final EdNotificationRepository repository;

    @Override
    public EdNotificationEvent enqueueRedacted(String visitId, String eventType, String sourceEventKey, String rawMessage) {
        var existing = repository.findBySourceEventKey(sourceEventKey);
        if (existing.isPresent()) {
            return existing.get();
        }
        return repository.save(EdNotificationEvent.builder()
                .visitId(visitId)
                .eventType(eventType)
                .sourceEventKey(sourceEventKey)
                .redactedMessage(PhiRedactionUtil.redact(rawMessage))
                .status("PENDING")
                .createdAt(Instant.now())
                .build());
    }
}
