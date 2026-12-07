package com.hospital.backend.service.impl;

import com.hospital.backend.model.IcuNotificationEvent;
import com.hospital.backend.repository.IcuNotificationRepository;
import com.hospital.backend.service.IcuNotificationService;
import com.hospital.backend.util.PhiRedactionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class IcuNotificationServiceImpl implements IcuNotificationService {

    private final IcuNotificationRepository repository;

    @Override
    public IcuNotificationEvent enqueueRedacted(String encounterId, String eventType, String sourceEventKey, String rawMessage) {
        var existing = repository.findBySourceEventKey(sourceEventKey);
        if (existing.isPresent()) {
            return existing.get();
        }
        return repository.save(IcuNotificationEvent.builder()
                .encounterId(encounterId)
                .eventType(eventType)
                .sourceEventKey(sourceEventKey)
                .redactedMessage(PhiRedactionUtil.redact(rawMessage))
                .status("PENDING")
                .createdAt(Instant.now())
                .build());
    }
}
