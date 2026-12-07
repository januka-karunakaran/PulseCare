package com.hospital.backend.service.impl;

import com.hospital.backend.model.RadiologyNotificationEvent;
import com.hospital.backend.repository.RadiologyNotificationRepository;
import com.hospital.backend.service.RadiologyNotificationService;
import com.hospital.backend.util.PhiRedactionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RadiologyNotificationServiceImpl implements RadiologyNotificationService {

    private final RadiologyNotificationRepository repository;

    @Override
    public RadiologyNotificationEvent enqueueRedacted(String orderId, String eventType, String sourceEventKey, String rawMessage) {
        var existing = repository.findBySourceEventKey(sourceEventKey);
        if (existing.isPresent()) {
            return existing.get();
        }
        return repository.save(RadiologyNotificationEvent.builder()
                .orderId(orderId)
                .eventType(eventType)
                .sourceEventKey(sourceEventKey)
                .redactedMessage(PhiRedactionUtil.redact(rawMessage))
                .status("PENDING")
                .createdAt(Instant.now())
                .build());
    }
}
