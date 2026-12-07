package com.hospital.backend.service.bloodbank;

import com.hospital.backend.model.bloodbank.BloodBankNotificationEvent;
import com.hospital.backend.repository.bloodbank.BloodBankNotificationEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BloodBankNotificationServiceTest {
    @Mock
    private BloodBankNotificationEventRepository repository;

    @InjectMocks
    private BloodBankNotificationService service;

    @Test
    void redactsPhiInOutboxNotifications() {
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        BloodBankNotificationEvent ev = service.enqueue("RECALL_ALERT", "Notify patient@example.com or 555-123-4567");
        assertFalse(ev.getRedactedMessage().contains("patient@example.com"));
        assertFalse(ev.getRedactedMessage().contains("555-123-4567"));
    }
}
