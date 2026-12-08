package com.hospital.backend.service.insurance;

import com.hospital.backend.model.insurance.FinanceNotificationEvent;
import com.hospital.backend.repository.insurance.FinanceNotificationEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinanceNotificationServiceTest {
    @Mock
    private FinanceNotificationEventRepository repository;

    @InjectMocks
    private FinanceNotificationService service;

    @Test
    void redactsPhiInFinanceOutbox() {
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        FinanceNotificationEvent ev = service.enqueue("CLAIM_UPDATE", "Notify patient@example.com 555-123-4567");
        assertFalse(ev.getRedactedMessage().contains("patient@example.com"));
        assertFalse(ev.getRedactedMessage().contains("555-123-4567"));
    }
}
