package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrNotificationEvent;
import com.hospital.backend.repository.ehr.EhrNotificationEventRepository;
import com.hospital.backend.util.PhiRedactionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EhrNotificationService {
    private final EhrNotificationEventRepository repository;

    public EhrNotificationEvent enqueue(String eventType, String rawMessage) {
        EhrNotificationEvent ev = new EhrNotificationEvent();
        ev.setEventType(eventType);
        ev.setRedactedMessage(PhiRedactionUtil.redact(rawMessage));
        return repository.save(ev);
    }
}
