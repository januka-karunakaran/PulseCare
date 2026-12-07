package com.hospital.backend.service;

import com.hospital.backend.model.IcuRespiratoryRecord;
import com.hospital.backend.repository.IcuRespiratoryRepository;
import com.hospital.backend.service.impl.IcuRespiratoryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IcuRespiratoryServiceTest {

    @Mock
    private IcuRespiratoryRepository repository;

    @InjectMocks
    private IcuRespiratoryServiceImpl service;

    @Test
    void recordSupport_setsManualNotLiveSource() {
        when(repository.save(any(IcuRespiratoryRecord.class))).thenAnswer(inv -> inv.getArgument(0));
        IcuRespiratoryRecord r = service.recordSupport("e1", "NIV", "FiO2 40%", "rt1");
        assertEquals("MANUAL_NOT_LIVE", r.getDataSource());
    }
}
