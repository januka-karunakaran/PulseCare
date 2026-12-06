package com.hospital.backend.service.impl;

import com.hospital.backend.model.SurgicalNotificationEvent;
import com.hospital.backend.repository.SurgicalNotificationRepository;
import com.hospital.backend.service.SurgicalNotificationService;
import com.hospital.backend.util.PhiRedactionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class SurgicalNotificationServiceImpl implements SurgicalNotificationService {

    private final SurgicalNotificationRepository repository;

    @Override
    public SurgicalNotificationEvent enqueueRedactedNotification(String caseId, String eventType, String sourceEventKey, String rawMessage) {
        var existing = repository.findBySourceEventKey(sourceEventKey);
        if (existing.isPresent()) {
            return existing.get();
        }
        String redacted = PhiRedactionUtil.redact(rawMessage);
        SurgicalNotificationEvent ev = SurgicalNotificationEvent.builder()
                .caseId(caseId)
                .eventType(eventType)
                .sourceEventKey(sourceEventKey)
                .redactedMessage(redacted)
                .status("PENDING")
                .createdAt(Instant.now())
                .build();
        return repository.save(ev);
    }
}
