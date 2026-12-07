package com.hospital.backend.service;

import com.hospital.backend.model.IcuShiftHandoff;
import com.hospital.backend.repository.IcuShiftHandoffRepository;
import com.hospital.backend.service.impl.IcuShiftHandoffServiceImpl;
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
class IcuShiftHandoffServiceTest {

    @Mock
    private IcuShiftHandoffRepository repository;

    @InjectMocks
    private IcuShiftHandoffServiceImpl service;

    @Test
    void acknowledgeHandoff_setsIncomingClinician() {
        IcuShiftHandoff h = IcuShiftHandoff.builder().id("h1").acknowledged(false).build();
        when(repository.findById("h1")).thenReturn(Optional.of(h));
        when(repository.save(any(IcuShiftHandoff.class))).thenAnswer(inv -> inv.getArgument(0));
        IcuShiftHandoff res = service.acknowledgeHandoff("h1", "nurse2");
        assertTrue(res.isAcknowledged());
        assertEquals("nurse2", res.getIncomingClinicianId());
    }
}
