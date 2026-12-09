package com.hospital.backend.service.portal;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PortalNotificationOutboxService {

    private final PortalContactVerificationService contactVerificationService;
    private final Set<String> processedIdempotencyKeys = ConcurrentHashMap.newKeySet();

    public boolean dispatchNotification(String patientId, String channel, String idempotencyKey) {
        if (!processedIdempotencyKeys.add(idempotencyKey)) {
            return false;
        }
        contactVerificationService.assertCanDispatchOutbound(patientId, channel);
        return true;
    }
}
