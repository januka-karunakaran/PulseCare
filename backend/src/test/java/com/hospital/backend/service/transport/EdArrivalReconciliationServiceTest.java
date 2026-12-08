package com.hospital.backend.service.transport;

import com.hospital.backend.model.transport.TransportHandoverRecord;
import com.hospital.backend.repository.transport.TransportHandoverRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EdArrivalReconciliationServiceTest {
    @Mock
    private TransportHandoverRepository handoverRepository;

    @InjectMocks
    private EdArrivalReconciliationService service;

    @Test
    void verifiesHandoverBeforeEdReconciliation() {
        when(handoverRepository.findByDispatchNumber("DISP-1")).thenReturn(Optional.empty());
        assertFalse(service.isHandoverCompletedForEd("DISP-1"));

        when(handoverRepository.findByDispatchNumber("DISP-2")).thenReturn(Optional.of(new TransportHandoverRecord()));
        assertTrue(service.isHandoverCompletedForEd("DISP-2"));
    }
}
