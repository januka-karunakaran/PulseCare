package com.hospital.backend.service;

import com.hospital.backend.model.EdAmbulanceHandoff;
import com.hospital.backend.repository.EdAmbulanceHandoffRepository;
import com.hospital.backend.service.impl.EdAmbulanceHandoffServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EdAmbulanceHandoffServiceTest {

    @Mock
    private EdAmbulanceHandoffRepository repository;

    @InjectMocks
    private EdAmbulanceHandoffServiceImpl service;

    @Test
    void recordManualHandoff_setsManualDataSource() {
        when(repository.findByVisitId("v1")).thenReturn(Optional.empty());
        when(repository.save(any(EdAmbulanceHandoff.class))).thenAnswer(inv -> inv.getArgument(0));
        EdAmbulanceHandoff h = service.recordManualHandoff("v1", "SBAR", "EMS-12", "nurse1");
        assertEquals("MANUAL_EXTERNAL_DISPATCH_NOT_CONNECTED", h.getDataSource());
    }
}
