package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.EdPreArrivalAlert;
import com.hospital.backend.repository.transport.EdPreArrivalAlertRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EdPreArrivalAlertServiceTest {
    @Mock
    private EdPreArrivalAlertRepository alertRepository;

    @InjectMocks
    private EdPreArrivalAlertService service;

    @Test
    void redactsPhiInEdPreArrivalAlert() {
        when(alertRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        EdPreArrivalAlert alert = service.sendPreAlert("DISP-1", "ED-MAIN", "Incoming patient@example.com 555-123-4567");
        assertFalse(alert.getSanitizedSummary().contains("patient@example.com"));
        assertFalse(alert.getSanitizedSummary().contains("555-123-4567"));
    }
}
