package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.FinanceNotificationEvent;
import com.hospital.backend.repository.insurance.FinanceNotificationEventRepository;
import com.hospital.backend.util.PhiRedactionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FinanceNotificationService {
    private final FinanceNotificationEventRepository repository;

    public FinanceNotificationEvent enqueue(String eventType, String rawMessage) {
        FinanceNotificationEvent ev = new FinanceNotificationEvent();
        ev.setEventType(eventType);
        ev.setRedactedMessage(PhiRedactionUtil.redact(rawMessage));
        return repository.save(ev);
    }
}
