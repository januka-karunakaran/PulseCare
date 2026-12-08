package com.hospital.backend.service.ehr;

import com.hospital.backend.model.ehr.EhrNotificationEvent;
import com.hospital.backend.repository.ehr.EhrNotificationEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EhrNotificationServiceTest {
    @Mock
    private EhrNotificationEventRepository repository;

    @InjectMocks
    private EhrNotificationService service;

    @Test
    void redactsPhiInEhrOutbox() {
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        EhrNotificationEvent ev = service.enqueue("NOTE_SIGNED", "Notify patient@example.com 555-123-4567");
        assertFalse(ev.getRedactedMessage().contains("patient@example.com"));
        assertFalse(ev.getRedactedMessage().contains("555-123-4567"));
    }
}
