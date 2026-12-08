package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportNotificationEvent;
import com.hospital.backend.repository.transport.TransportNotificationEventRepository;
import com.hospital.backend.util.PhiRedactionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransportNotificationService {
    private final TransportNotificationEventRepository repository;

    public TransportNotificationEvent enqueue(String eventType, String rawMessage) {
        TransportNotificationEvent ev = new TransportNotificationEvent();
        ev.setEventType(eventType);
        ev.setRedactedMessage(PhiRedactionUtil.redact(rawMessage));
        return repository.save(ev);
    }
}
