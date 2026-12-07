package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodBankNotificationEvent;
import com.hospital.backend.repository.bloodbank.BloodBankNotificationEventRepository;
import com.hospital.backend.util.PhiRedactionUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BloodBankNotificationService {
    private final BloodBankNotificationEventRepository repository;

    public BloodBankNotificationEvent enqueue(String eventType, String rawMessage) {
        BloodBankNotificationEvent event = new BloodBankNotificationEvent();
        event.setEventType(eventType);
        event.setRedactedMessage(PhiRedactionUtil.redact(rawMessage));
        return repository.save(event);
    }
}
